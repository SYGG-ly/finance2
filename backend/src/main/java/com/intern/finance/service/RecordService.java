package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intern.finance.common.BusinessException;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.RecordQueryRequest;
import com.intern.finance.dto.RecordSaveRequest;
import com.intern.finance.entity.FinanceCategory;
import com.intern.finance.entity.FinanceRecord;
import com.intern.finance.mapper.FinanceCategoryMapper;
import com.intern.finance.entity.FinanceBankCard;
import com.intern.finance.mapper.FinanceBankCardMapper;
import com.intern.finance.mapper.FinanceRecordMapper;
import com.intern.finance.security.AuthUser;
import com.intern.finance.security.CurrentUserHolder;
import com.intern.finance.vo.FinanceRecordVO;
import com.intern.finance.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
    private final OperationLogService operationLogService;

    public PageResponse<FinanceRecordVO> page(RecordQueryRequest request) {
        validateQuery(request);
        Page<FinanceRecord> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<FinanceRecord> result = recordMapper.selectPage(page, buildWrapper(request, true));
        Map<Long, String> categoryNames = getCategoryNameMap();
        Map<Long, FinanceBankCard> bankCardMap = getBankCardMap();
        List<FinanceRecordVO> records = result.getRecords().stream().map(record -> {
            FinanceRecordVO vo = new FinanceRecordVO();
            vo.setId(record.getId());
            vo.setRecordType(record.getRecordType());
            vo.setCategoryId(record.getCategoryId());
            vo.setCategoryName(categoryNames.get(record.getCategoryId()));
            vo.setAmount(record.getAmount());
            vo.setBusinessDate(record.getBusinessDate());
            vo.setRemark(record.getRemark());
            vo.setCreatorId(record.getCreatorId());
            vo.setCreatorName(record.getCreatorName());
            vo.setCreatedAt(record.getCreatedAt());
            fillBankCardInfo(vo, record, bankCardMap);
            return vo;
        }).toList();
        Page<FinanceRecordVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(records);
        return PageResponse.of(voPage);
    }

    public FinanceRecordVO getById(Long id) {
        FinanceRecord record = requireRecord(id);
        assertRecordPermission(record);
        Map<Long, String> categoryNames = getCategoryNameMap();
        Map<Long, FinanceBankCard> bankCardMap = getBankCardMap();
        FinanceRecordVO vo = new FinanceRecordVO();
        vo.setId(record.getId());
        vo.setRecordType(record.getRecordType());
        vo.setCategoryId(record.getCategoryId());
        vo.setCategoryName(categoryNames.get(record.getCategoryId()));
        vo.setAmount(record.getAmount());
        vo.setBusinessDate(record.getBusinessDate());
        vo.setRemark(record.getRemark());
        vo.setCreatorId(record.getCreatorId());
        vo.setCreatorName(record.getCreatorName());
        vo.setCreatedAt(record.getCreatedAt());
        fillBankCardInfo(vo, record, bankCardMap);
        return vo;
    }

    public FinanceRecordVO create(RecordSaveRequest request) {
        FinanceCategory category = requireCategory(request.getCategoryId());
        validateRecordType(request.getRecordType(), category.getCategoryType());
        validateBankCard(request.getBankCardId());
        AuthUser currentUser = CurrentUserHolder.get();
        FinanceRecord record = new FinanceRecord();
        record.setRecordType(request.getRecordType());
        record.setCategoryId(request.getCategoryId());
        record.setAmount(request.getAmount());
        record.setBusinessDate(request.getBusinessDate());
        record.setRemark(request.getRemark());
        record.setBankCardId(request.getBankCardId());
        record.setCreatorId(currentUser.getUserId());
        record.setCreatorName(currentUser.getUsername());
        record.setDeleted(0);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        recordMapper.insert(record);
        operationLogService.log("收支记录", "新增", "/api/finance/records", "POST", String.valueOf(request), 1);
        return getById(record.getId());
    }

    public FinanceRecordVO update(Long id, RecordSaveRequest request) {
        FinanceRecord record = requireRecord(id);
        assertRecordPermission(record);
        FinanceCategory category = requireCategory(request.getCategoryId());
        validateRecordType(request.getRecordType(), category.getCategoryType());
        validateBankCard(request.getBankCardId());
        record.setRecordType(request.getRecordType());
        record.setCategoryId(request.getCategoryId());
        record.setAmount(request.getAmount());
        record.setBusinessDate(request.getBusinessDate());
        record.setRemark(request.getRemark());
        record.setBankCardId(request.getBankCardId());
        record.setUpdatedAt(LocalDateTime.now());
        recordMapper.updateById(record);
        operationLogService.log("收支记录", "编辑", "/api/finance/records/" + id, "PUT", String.valueOf(request), 1);
        return getById(id);
    }

    public void delete(Long id) {
        FinanceRecord record = requireRecord(id);
        assertRecordPermission(record);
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


    private void validateBankCard(Long bankCardId) {
        if (bankCardId == null) {
            return;
        }
        FinanceBankCard card = bankCardMapper.selectById(bankCardId);
        if (card == null || !Objects.equals(card.getDeleted(), 0)) {
            throw new BusinessException("??????");
        }
        if (!Objects.equals(card.getStatus(), 1)) {
            throw new BusinessException("??????");
        }
    }

    private Map<Long, FinanceBankCard> getBankCardMap() {
        List<FinanceBankCard> cards = bankCardMapper.selectList(
            new LambdaQueryWrapper<FinanceBankCard>().eq(FinanceBankCard::getDeleted, 0));
        Map<Long, FinanceBankCard> map = new HashMap<>();
        for (FinanceBankCard card : cards) {
            map.put(card.getId(), card);
        }
        return map;
    }

    private void fillBankCardInfo(FinanceRecordVO vo, FinanceRecord record, Map<Long, FinanceBankCard> bankCardMap) {
        if (record.getBankCardId() == null) {
            return;
        }
        FinanceBankCard card = bankCardMap.get(record.getBankCardId());
        if (card == null) {
            return;
        }
        vo.setBankCardId(record.getBankCardId());
        vo.setBankName(card.getBankName());
        vo.setCardName(card.getCardName());
        vo.setCardNumber(card.getCardNumber());
    }

    private Map<Long, String> getCategoryNameMap() {
        Map<Long, String> categoryNames = new HashMap<>();
        categoryMapper.selectList(new LambdaQueryWrapper<FinanceCategory>().eq(FinanceCategory::getDeleted, 0))
            .forEach(category -> categoryNames.put(category.getId(), category.getCategoryName()));
        return categoryNames;
    }
}
