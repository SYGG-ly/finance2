package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intern.finance.common.BusinessException;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.BankCardQueryRequest;
import com.intern.finance.dto.BankCardSaveRequest;
import com.intern.finance.dto.BankCardStatusRequest;
import com.intern.finance.entity.FinanceBankCard;
import com.intern.finance.entity.FinanceRecord;
import com.intern.finance.mapper.FinanceBankCardMapper;
import com.intern.finance.mapper.FinanceRecordMapper;
import com.intern.finance.security.AuthUser;
import com.intern.finance.security.CurrentUserHolder;
import com.intern.finance.vo.BankCardVO;
import com.intern.finance.vo.FinanceRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BankCardService {

    private final FinanceBankCardMapper bankCardMapper;
    private final FinanceRecordMapper recordMapper;
    private final OperationLogService operationLogService;

    private static final Set<String> VALID_CARD_TYPES = Set.of("储蓄卡", "信用卡", "其他");

    public PageResponse<BankCardVO> page(BankCardQueryRequest request) {
        Page<FinanceBankCard> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<FinanceBankCard> wrapper = buildQueryWrapper(request);
        Page<FinanceBankCard> result = bankCardMapper.selectPage(page, wrapper);
        List<BankCardVO> voList = toBankCardVOList(result.getRecords(), false);
        Page<BankCardVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(voList);
        return PageResponse.of(voPage);
    }

    public BankCardVO detail(Long id) {
        FinanceBankCard card = requireBankCard(id);
        BankCardVO vo = toBankCardVO(card, true);
        return vo;
    }

    public BankCardVO create(BankCardSaveRequest request) {
        validateCardType(request.getCardType());
        AuthUser currentUser = CurrentUserHolder.get();
        FinanceBankCard card = new FinanceBankCard();
        fillCard(card, request);
        card.setCreatorId(currentUser.getUserId());
        card.setCreatorName(currentUser.getUsername());
        card.setCreatedAt(LocalDateTime.now());
        card.setUpdatedAt(LocalDateTime.now());
        card.setDeleted(0);
        bankCardMapper.insert(card);
        operationLogService.log("银行卡管理", "新增", "/api/finance/bank-cards", "POST", String.valueOf(request), 1);
        return detail(card.getId());
    }

    public BankCardVO update(Long id, BankCardSaveRequest request) {
        FinanceBankCard card = requireBankCard(id);
        validateCardType(request.getCardType());
        fillCard(card, request);
        card.setUpdatedAt(LocalDateTime.now());
        bankCardMapper.updateById(card);
        operationLogService.log("银行卡管理", "编辑", "/api/finance/bank-cards/" + id, "PUT", String.valueOf(request), 1);
        return detail(id);
    }

    public void toggleStatus(Long id, BankCardStatusRequest request) {
        FinanceBankCard card = requireBankCard(id);
        card.setStatus(request.getStatus());
        card.setUpdatedAt(LocalDateTime.now());
        bankCardMapper.updateById(card);
        String action = Objects.equals(request.getStatus(), 1) ? "启用" : "禁用";
        operationLogService.log("银行卡管理", action, "/api/finance/bank-cards/" + id + "/status", "PUT", String.valueOf(request), 1);
    }

    public void delete(Long id) {
        FinanceBankCard card = requireBankCard(id);
        card.setDeleted(1);
        card.setUpdatedAt(LocalDateTime.now());
        bankCardMapper.updateById(card);
        operationLogService.log("银行卡管理", "删除", "/api/finance/bank-cards/" + id, "DELETE", String.valueOf(id), 1);
    }

    public PageResponse<FinanceRecordVO> findRecords(Long cardId, long pageNum, long pageSize) {
        FinanceBankCard card = requireBankCard(cardId);
        Page<FinanceRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<FinanceRecord> wrapper = new LambdaQueryWrapper<FinanceRecord>()
            .eq(FinanceRecord::getBankCardId, cardId)
            .eq(FinanceRecord::getDeleted, 0)
            .orderByDesc(FinanceRecord::getBusinessDate)
            .orderByDesc(FinanceRecord::getId);
        Page<FinanceRecord> result = recordMapper.selectPage(page, wrapper);
        List<FinanceRecordVO> voList = result.getRecords().stream().map(record -> {
            FinanceRecordVO vo = new FinanceRecordVO();
            vo.setId(record.getId());
            vo.setRecordType(record.getRecordType());
            vo.setCategoryId(record.getCategoryId());
            vo.setAmount(record.getAmount());
            vo.setBusinessDate(record.getBusinessDate());
            vo.setRemark(record.getRemark());
            vo.setCreatorId(record.getCreatorId());
            vo.setCreatorName(record.getCreatorName());
            vo.setCreatedAt(record.getCreatedAt());
            return vo;
        }).toList();
        Page<FinanceRecordVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(voList);
        return PageResponse.of(voPage);
    }

    public List<BankCardVO> getEnabledOptions() {
        List<FinanceBankCard> cards = bankCardMapper.selectList(new LambdaQueryWrapper<FinanceBankCard>()
            .eq(FinanceBankCard::getDeleted, 0)
            .eq(FinanceBankCard::getStatus, 1)
            .orderByAsc(FinanceBankCard::getId));
        return toBankCardVOList(cards, false);
    }

    public FinanceBankCard requireBankCard(Long id) {
        FinanceBankCard card = bankCardMapper.selectById(id);
        if (card == null || !Objects.equals(card.getDeleted(), 0)) {
            throw new BusinessException("银行卡不存在");
        }
        return card;
    }

    private LambdaQueryWrapper<FinanceBankCard> buildQueryWrapper(BankCardQueryRequest request) {
        LambdaQueryWrapper<FinanceBankCard> wrapper = new LambdaQueryWrapper<FinanceBankCard>()
            .eq(FinanceBankCard::getDeleted, 0)
            .orderByDesc(FinanceBankCard::getCreatedAt)
            .orderByDesc(FinanceBankCard::getId);
        if (request.getBankName() != null && !request.getBankName().isBlank()) {
            wrapper.like(FinanceBankCard::getBankName, request.getBankName());
        }
        if (request.getCardName() != null && !request.getCardName().isBlank()) {
            wrapper.like(FinanceBankCard::getCardName, request.getCardName());
        }
        if (request.getCardType() != null && !request.getCardType().isBlank()) {
            wrapper.eq(FinanceBankCard::getCardType, request.getCardType());
        }
        if (request.getStatus() != null) {
            wrapper.eq(FinanceBankCard::getStatus, request.getStatus());
        }
        return wrapper;
    }

    private List<BankCardVO> toBankCardVOList(List<FinanceBankCard> cards, boolean includeBreakdown) {
        if (cards.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> cardIds = new HashSet<>();
        cards.forEach(c -> cardIds.add(c.getId()));
        Map<Long, BigDecimal[]> balanceMap = getBalanceMap(cardIds);
        return cards.stream().map(card -> {
            BankCardVO vo = toBankCardVO(card, includeBreakdown);
            BigDecimal[] totals = balanceMap.get(card.getId());
            if (totals != null) {
                vo.setCurrentBalance(card.getInitialBalance().add(totals[0]).subtract(totals[1]));
            } else {
                vo.setCurrentBalance(card.getInitialBalance());
            }
            return vo;
        }).toList();
    }

    private BankCardVO toBankCardVO(FinanceBankCard card, boolean includeBreakdown) {
        BankCardVO vo = new BankCardVO();
        vo.setId(card.getId());
        vo.setBankName(card.getBankName());
        vo.setCardName(card.getCardName());
        vo.setCardNumber(card.getCardNumber());
        vo.setCardType(card.getCardType());
        vo.setInitialBalance(card.getInitialBalance());
        vo.setStatus(card.getStatus());
        vo.setRemark(card.getRemark());
        vo.setCreatorId(card.getCreatorId());
        vo.setCreatorName(card.getCreatorName());
        vo.setCreatedAt(card.getCreatedAt());

        if (includeBreakdown) {
            BigDecimal[] totals = getBalanceMap(Set.of(card.getId())).get(card.getId());
            if (totals != null) {
                vo.setIncomeTotal(totals[0]);
                vo.setExpenseTotal(totals[1]);
                vo.setCurrentBalance(card.getInitialBalance().add(totals[0]).subtract(totals[1]));
            } else {
                vo.setIncomeTotal(BigDecimal.ZERO);
                vo.setExpenseTotal(BigDecimal.ZERO);
                vo.setCurrentBalance(card.getInitialBalance());
            }
        }
        return vo;
    }

    private Map<Long, BigDecimal[]> getBalanceMap(Set<Long> cardIds) {
        if (cardIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<FinanceRecord> records = recordMapper.selectList(new LambdaQueryWrapper<FinanceRecord>()
            .in(FinanceRecord::getBankCardId, cardIds)
            .eq(FinanceRecord::getDeleted, 0));
        Map<Long, BigDecimal[]> map = new HashMap<>();
        for (FinanceRecord r : records) {
            Long bcId = r.getBankCardId();
            if (bcId == null) continue;
            BigDecimal[] totals = map.computeIfAbsent(bcId, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
            if ("INCOME".equals(r.getRecordType())) {
                totals[0] = totals[0].add(r.getAmount());
            } else if ("EXPENSE".equals(r.getRecordType())) {
                totals[1] = totals[1].add(r.getAmount());
            }
        }
        return map;
    }

    private void validateCardType(String cardType) {
        if (!VALID_CARD_TYPES.contains(cardType)) {
            throw new BusinessException("卡类型不合法，仅支持：储蓄卡、信用卡、其他");
        }
    }

    private void fillCard(FinanceBankCard card, BankCardSaveRequest request) {
        card.setBankName(request.getBankName());
        card.setCardName(request.getCardName());
        card.setCardNumber(request.getCardNumber());
        card.setCardType(request.getCardType());
        card.setInitialBalance(request.getInitialBalance());
        card.setStatus(request.getStatus());
        card.setRemark(request.getRemark());
    }
}
