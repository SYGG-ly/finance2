package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intern.finance.common.BusinessException;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.BankCardLogQueryRequest;
import com.intern.finance.entity.FinanceBankCard;
import com.intern.finance.entity.FinanceBankCardLog;
import com.intern.finance.mapper.FinanceBankCardLogMapper;
import com.intern.finance.security.AuthUser;
import com.intern.finance.security.CurrentUserHolder;
import com.intern.finance.vo.BankCardLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BankCardLogService {

    private final FinanceBankCardLogMapper bankCardLogMapper;

    public PageResponse<BankCardLogVO> page(BankCardLogQueryRequest request) {
        Page<FinanceBankCardLog> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<FinanceBankCardLog> wrapper = new LambdaQueryWrapper<FinanceBankCardLog>()
            .orderByDesc(FinanceBankCardLog::getOperationTime)
            .orderByDesc(FinanceBankCardLog::getId);
        if (request.getBankCardId() != null) {
            wrapper.eq(FinanceBankCardLog::getBankCardId, request.getBankCardId());
        }
        if (request.getOperationType() != null && !request.getOperationType().isBlank()) {
            wrapper.eq(FinanceBankCardLog::getOperationType, request.getOperationType());
        }
        if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
            wrapper.and(item -> item.like(FinanceBankCardLog::getCardName, request.getKeyword())
                .or()
                .like(FinanceBankCardLog::getBankName, request.getKeyword())
                .or()
                .like(FinanceBankCardLog::getDescription, request.getKeyword()));
        }
        if (request.getStartTime() != null) {
            wrapper.ge(FinanceBankCardLog::getOperationTime, request.getStartTime());
        }
        if (request.getEndTime() != null) {
            wrapper.le(FinanceBankCardLog::getOperationTime, request.getEndTime());
        }
        Page<FinanceBankCardLog> result = bankCardLogMapper.selectPage(page, wrapper);
        Page<BankCardLogVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).toList());
        return PageResponse.of(voPage);
    }

    public void log(FinanceBankCard card, String operationType, BigDecimal amount, Long recordId, String description) {
        validateAmount(operationType, amount);
        AuthUser currentUser = CurrentUserHolder.get();
        FinanceBankCardLog log = new FinanceBankCardLog();
        log.setBankCardId(card.getId());
        log.setCardName(card.getCardName());
        log.setBankName(card.getBankName());
        log.setCardNoMasked(maskCardNo(card.getCardNoMasked()));
        log.setOperationType(operationType);
        log.setAmount(amount);
        log.setRecordId(recordId);
        log.setDescription(description);
        log.setOperatorId(currentUser.getUserId());
        log.setOperatorName(currentUser.getUsername());
        log.setOperationTime(LocalDateTime.now());
        bankCardLogMapper.insert(log);
    }

    public static String maskCardNo(String cardNo) {
        if (cardNo == null || cardNo.isBlank()) {
            return "";
        }
        String digits = cardNo.replaceAll("\\D", "");
        if (digits.length() < 4) {
            return "*".repeat(digits.length());
        }
        String last4 = digits.substring(digits.length() - 4);
        return "**** **** **** " + last4;
    }

    public static void validateAmount(String operationType, BigDecimal amount) {
        if (Objects.equals(operationType, "INCOME") || Objects.equals(operationType, "EXPENSE")) {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("收入/支出日志金额必须大于 0");
            }
        }
    }

    private BankCardLogVO toVO(FinanceBankCardLog log) {
        BankCardLogVO vo = new BankCardLogVO();
        vo.setId(log.getId());
        vo.setBankCardId(log.getBankCardId());
        vo.setCardName(log.getCardName());
        vo.setBankName(log.getBankName());
        vo.setCardNoMasked(maskCardNo(log.getCardNoMasked()));
        vo.setOperationType(log.getOperationType());
        vo.setAmount(log.getAmount());
        vo.setRecordId(log.getRecordId());
        vo.setDescription(log.getDescription());
        vo.setOperatorId(log.getOperatorId());
        vo.setOperatorName(log.getOperatorName());
        vo.setOperationTime(log.getOperationTime());
        return vo;
    }
}
