package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intern.finance.common.BusinessException;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.RecordQueryRequest;
import com.intern.finance.dto.RecordSaveRequest;
import com.intern.finance.entity.FinanceCategory;
import com.intern.finance.entity.FinanceBankCard;
import com.intern.finance.entity.FinanceRecord;
import com.intern.finance.mapper.FinanceCategoryMapper;
import com.intern.finance.mapper.FinanceBankCardMapper;
import com.intern.finance.mapper.FinanceRecordMapper;
import com.intern.finance.security.AuthUser;
import com.intern.finance.security.CurrentUserHolder;
import com.intern.finance.vo.FinanceRecordVO;
import com.intern.finance.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RecordService {

    private final FinanceRecordMapper recordMapper;
    private final FinanceCategoryMapper categoryMapper;
    private final FinanceBankCardMapper bankCardMapper;
    private final BankCardService bankCardService;
    private final BankCardLogService bankCardLogService;
    private final OperationLogService operationLogService;

    public PageResponse<FinanceRecordVO> page(RecordQueryRequest request) {
        validateQuery(request);
        Page<FinanceRecord> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<FinanceRecord> result = recordMapper.selectPage(page, buildWrapper(request, true));
        Map<Long, String> categoryNames = getCategoryNameMap();
        Map<Long, FinanceBankCard> bankCardMap = getBankCardMap();
        List<FinanceRecordVO> records = result.getRecords().stream().map(record -> {
            return toVO(record, categoryNames, bankCardMap);
        }).toList();
        Page<FinanceRecordVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(records);
        return PageResponse.of(voPage);
    }

    public FinanceRecordVO getById(Long id) {
        FinanceRecord record = requireRecord(id);
        assertRecordPermission(record);
        Map<Long, String> categoryNames = getCategoryNameMap();
        return toVO(record, categoryNames, getBankCardMap());
    }

    @Transactional
    public FinanceRecordVO create(RecordSaveRequest request) {
        FinanceCategory category = requireCategory(request.getCategoryId());
        validateRecordType(request.getRecordType(), category.getCategoryType());
        FinanceBankCard bankCard = request.getBankCardId() == null ? null : bankCardService.requireAvailableCard(request.getBankCardId());
        AuthUser currentUser = CurrentUserHolder.get();
        FinanceRecord record = new FinanceRecord();
        record.setRecordType(request.getRecordType());
        record.setCategoryId(request.getCategoryId());
        record.setBankCardId(request.getBankCardId());
        record.setAmount(request.getAmount());
        record.setBusinessDate(request.getBusinessDate());
        record.setRemark(request.getRemark());
        record.setCreatorId(currentUser.getUserId());
        record.setCreatorName(currentUser.getUsername());
        record.setDeleted(0);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        if (bankCard != null) {
            bankCardService.applyRecordDelta(bankCard, record.getRecordType(), record.getAmount());
        }
        recordMapper.insert(record);
        logBankCardMoney(record, bankCard, "新增收支记录");
        operationLogService.log("收支记录", "新增", "/api/finance/records", "POST", String.valueOf(request), 1);
        return getById(record.getId());
    }

    @Transactional
    public FinanceRecordVO update(Long id, RecordSaveRequest request) {
        FinanceRecord record = requireRecord(id);
        assertRecordPermission(record);
        FinanceRecord oldRecord = copyRecord(record);
        FinanceBankCard oldBankCard = oldRecord.getBankCardId() == null ? null : bankCardService.requireAvailableCard(oldRecord.getBankCardId());
        FinanceCategory category = requireCategory(request.getCategoryId());
        validateRecordType(request.getRecordType(), category.getCategoryType());
        FinanceBankCard bankCard = request.getBankCardId() == null ? null : bankCardService.requireAvailableCard(request.getBankCardId());
        if (oldBankCard != null) {
            bankCardService.rollbackRecordDelta(oldBankCard, oldRecord.getRecordType(), oldRecord.getAmount());
        }
        if (bankCard != null) {
            bankCardService.applyRecordDelta(bankCard, request.getRecordType(), request.getAmount());
        }
        record.setRecordType(request.getRecordType());
        record.setCategoryId(request.getCategoryId());
        record.setBankCardId(request.getBankCardId());
        record.setAmount(request.getAmount());
        record.setBusinessDate(request.getBusinessDate());
        record.setRemark(request.getRemark());
        record.setUpdatedAt(LocalDateTime.now());
        recordMapper.updateById(record);
        logBankCardMoney(record, bankCard, "编辑收支记录");
        operationLogService.log("收支记录", "编辑", "/api/finance/records/" + id, "PUT", String.valueOf(request), 1);
        return getById(id);
    }

    @Transactional
    public void delete(Long id) {
        FinanceRecord record = requireRecord(id);
        assertRecordPermission(record);
        FinanceBankCard bankCard = record.getBankCardId() == null ? null : bankCardService.requireAvailableCard(record.getBankCardId());
        if (bankCard != null) {
            bankCardService.rollbackRecordDelta(bankCard, record.getRecordType(), record.getAmount());
        }
        record.setDeleted(1);
        record.setUpdatedAt(LocalDateTime.now());
        recordMapper.updateById(record);
        operationLogService.log("收支记录", "删除", "/api/finance/records/" + id, "DELETE", String.valueOf(id), 1);
    }

    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要删除的记录");
        }
        for (Long id : ids) {
            delete(id);
        }
        operationLogService.log("收支记录", "批量删除", "/api/finance/records/batch-delete", "POST", String.valueOf(ids), 1);
    }

    public StatisticsVO statistics(RecordQueryRequest request) {
        validateQuery(request);
        BigDecimal totalIncome = sumByType(request, "INCOME");
        BigDecimal totalExpense = sumByType(request, "EXPENSE");
        return new StatisticsVO(totalIncome, totalExpense, totalIncome.subtract(totalExpense));
    }

    private BigDecimal sumByType(RecordQueryRequest request, String type) {
        List<FinanceRecord> records = recordMapper.selectList(buildWrapper(request, false).eq(FinanceRecord::getRecordType, type));
        return records.stream().map(FinanceRecord::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private LambdaQueryWrapper<FinanceRecord> buildWrapper(RecordQueryRequest request, boolean includeOrder) {
        LambdaQueryWrapper<FinanceRecord> wrapper = new LambdaQueryWrapper<FinanceRecord>()
            .eq(FinanceRecord::getDeleted, 0);
        if (request.getRecordType() != null && !request.getRecordType().isBlank()) {
            wrapper.eq(FinanceRecord::getRecordType, request.getRecordType());
        }
        if (request.getCategoryId() != null) {
            wrapper.eq(FinanceRecord::getCategoryId, request.getCategoryId());
        }
        if (request.getBankCardId() != null) {
            wrapper.eq(FinanceRecord::getBankCardId, request.getBankCardId());
        }
        if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
            wrapper.like(FinanceRecord::getRemark, request.getKeyword());
        }
        if (request.getStartDate() != null) {
            wrapper.ge(FinanceRecord::getBusinessDate, request.getStartDate());
        }
        if (request.getEndDate() != null) {
            wrapper.le(FinanceRecord::getBusinessDate, request.getEndDate());
        }
        AuthUser currentUser = CurrentUserHolder.get();
        if (!isAdmin(currentUser)) {
            wrapper.eq(FinanceRecord::getCreatorId, currentUser.getUserId());
        }
        if (includeOrder) {
            wrapper.orderByDesc(FinanceRecord::getBusinessDate).orderByDesc(FinanceRecord::getId);
        }
        return wrapper;
    }

    private void validateQuery(RecordQueryRequest request) {
        if (request.getStartDate() != null && request.getEndDate() != null
            && request.getStartDate().isAfter(request.getEndDate())) {
            throw new BusinessException("开始时间不能大于结束时间");
        }
    }

    private boolean isAdmin(AuthUser currentUser) {
        return "SUPER_ADMIN".equals(currentUser.getRoleCode()) || "FINANCE_ADMIN".equals(currentUser.getRoleCode());
    }

    private void assertRecordPermission(FinanceRecord record) {
        AuthUser currentUser = CurrentUserHolder.get();
        if (!isAdmin(currentUser) && !Objects.equals(currentUser.getUserId(), record.getCreatorId())) {
            throw new BusinessException("无权操作他人的收支记录");
        }
    }

    private FinanceCategory requireCategory(Long id) {
        FinanceCategory category = categoryMapper.selectById(id);
        if (category == null || !Objects.equals(category.getDeleted(), 0) || !Objects.equals(category.getStatus(), 1)) {
            throw new BusinessException("分类不存在或已禁用");
        }
        return category;
    }

    private FinanceRecord requireRecord(Long id) {
        FinanceRecord record = recordMapper.selectById(id);
        if (record == null || !Objects.equals(record.getDeleted(), 0)) {
            throw new BusinessException("收支记录不存在");
        }
        return record;
    }

    private void validateRecordType(String recordType, String categoryType) {
        if (!Objects.equals(recordType, categoryType)) {
            throw new BusinessException("收支类型与分类类型不一致");
        }
    }

    private FinanceRecord copyRecord(FinanceRecord source) {
        FinanceRecord record = new FinanceRecord();
        record.setId(source.getId());
        record.setRecordType(source.getRecordType());
        record.setCategoryId(source.getCategoryId());
        record.setBankCardId(source.getBankCardId());
        record.setAmount(source.getAmount());
        record.setBusinessDate(source.getBusinessDate());
        record.setRemark(source.getRemark());
        record.setCreatorId(source.getCreatorId());
        record.setCreatorName(source.getCreatorName());
        record.setCreatedAt(source.getCreatedAt());
        record.setUpdatedAt(source.getUpdatedAt());
        record.setDeleted(source.getDeleted());
        return record;
    }

    private Map<Long, String> getCategoryNameMap() {
        Map<Long, String> categoryNames = new HashMap<>();
        categoryMapper.selectList(new LambdaQueryWrapper<FinanceCategory>().eq(FinanceCategory::getDeleted, 0))
            .forEach(category -> categoryNames.put(category.getId(), category.getCategoryName()));
        return categoryNames;
    }

    private Map<Long, FinanceBankCard> getBankCardMap() {
        Map<Long, FinanceBankCard> bankCards = new HashMap<>();
        bankCardMapper.selectList(new LambdaQueryWrapper<FinanceBankCard>().eq(FinanceBankCard::getDeleted, 0))
            .forEach(card -> bankCards.put(card.getId(), card));
        return bankCards;
    }

    private void logBankCardMoney(FinanceRecord record, FinanceBankCard bankCard, String description) {
        if (bankCard == null) {
            return;
        }
        bankCardLogService.log(bankCard, record.getRecordType(), record.getAmount(), record.getId(), description);
    }

    private FinanceRecordVO toVO(FinanceRecord record, Map<Long, String> categoryNames, Map<Long, FinanceBankCard> bankCardMap) {
        FinanceRecordVO vo = new FinanceRecordVO();
        vo.setId(record.getId());
        vo.setRecordType(record.getRecordType());
        vo.setCategoryId(record.getCategoryId());
        vo.setCategoryName(categoryNames.get(record.getCategoryId()));
        vo.setBankCardId(record.getBankCardId());
        FinanceBankCard bankCard = bankCardMap.get(record.getBankCardId());
        if (bankCard != null) {
            vo.setBankCardName(bankCard.getCardName());
            vo.setBankName(bankCard.getBankName());
            vo.setCardNoMasked(BankCardLogService.maskCardNo(bankCard.getCardNoMasked()));
        }
        vo.setAmount(record.getAmount());
        vo.setBusinessDate(record.getBusinessDate());
        vo.setRemark(record.getRemark());
        vo.setCreatorId(record.getCreatorId());
        vo.setCreatorName(record.getCreatorName());
        vo.setCreatedAt(record.getCreatedAt());
        return vo;
    }
}
