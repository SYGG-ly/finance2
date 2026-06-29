package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.intern.finance.common.BusinessException;
import com.intern.finance.common.PageResponse;
import com.intern.finance.dto.BankCardQueryRequest;
import com.intern.finance.dto.BankCardSaveRequest;
import com.intern.finance.entity.FinanceBankCard;
import com.intern.finance.entity.FinanceRecord;
import com.intern.finance.entity.SysUser;
import com.intern.finance.mapper.FinanceBankCardMapper;
import com.intern.finance.mapper.FinanceRecordMapper;
import com.intern.finance.mapper.SysUserMapper;
import com.intern.finance.security.AuthUser;
import com.intern.finance.security.CurrentUserHolder;
import com.intern.finance.vo.BankCardBalanceTrendVO;
import com.intern.finance.vo.BankCardExpenseRankVO;
import com.intern.finance.vo.BankCardOptionVO;
import com.intern.finance.vo.BankCardStatisticsVO;
import com.intern.finance.vo.BankCardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BankCardService {

    private final FinanceBankCardMapper bankCardMapper;
    private final FinanceRecordMapper recordMapper;
    private final SysUserMapper userMapper;
    private final BankCardLogService bankCardLogService;
    private final OperationLogService operationLogService;

    public PageResponse<BankCardVO> page(BankCardQueryRequest request) {
        Page<FinanceBankCard> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<FinanceBankCard> result = bankCardMapper.selectPage(page, buildWrapper(request, true));
        Page<BankCardVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).toList());
        return PageResponse.of(voPage);
    }

    public List<BankCardOptionVO> options() {
        BankCardQueryRequest request = new BankCardQueryRequest();
        request.setStatus(1);
        return bankCardMapper.selectList(buildWrapper(request, true)).stream()
            .map(card -> new BankCardOptionVO(card.getId(), card.getCardName(), card.getBankName(), card.getCardNoMasked(), card.getIsDefault()))
            .toList();
    }

    public BankCardVO getById(Long id) {
        return toVO(requireCard(id));
    }

    @Transactional
    public BankCardVO create(BankCardSaveRequest request) {
        AuthUser currentUser = CurrentUserHolder.get();
        validateCardNo(request.getCardNo());
        FinanceBankCard card = new FinanceBankCard();
        fillCard(card, request);
        resolveBindUser(card, request.getBindUserId());
        BigDecimal initialBalance = normalizeBalance(request.getInitialBalance());
        card.setInitialBalance(initialBalance);
        card.setBalance(initialBalance);
        card.setCreatorId(currentUser.getUserId());
        card.setCreatorName(currentUser.getUsername());
        card.setDeleted(0);
        card.setCreatedAt(LocalDateTime.now());
        card.setUpdatedAt(LocalDateTime.now());
        if (Objects.equals(card.getIsDefault(), 1)) {
            clearDefaultCards(currentUser);
        }
        bankCardMapper.insert(card);
        bankCardLogService.log(card, "CREATE", null, null, "添加银行卡");
        operationLogService.log("银行卡管理", "CREATE", "/api/finance/bank-cards", "POST", safeParam(card), 1);
        return getById(card.getId());
    }

    @Transactional
    public BankCardVO update(Long id, BankCardSaveRequest request) {
        FinanceBankCard card = requireCard(id);
        validateCardNo(request.getCardNo());
        fillCard(card, request);
        resolveBindUser(card, request.getBindUserId());
        card.setUpdatedAt(LocalDateTime.now());
        if (Objects.equals(card.getIsDefault(), 1)) {
            clearDefaultCards(CurrentUserHolder.get());
        }
        bankCardMapper.updateById(card);
        bankCardLogService.log(card, "UPDATE", null, null, "修改银行卡信息");
        operationLogService.log("银行卡管理", "UPDATE", "/api/finance/bank-cards/" + id, "PUT", safeParam(card), 1);
        return getById(id);
    }

    @Transactional
    public void unbind(Long id) {
        FinanceBankCard card = requireCard(id);
        long usedCount = recordMapper.selectCount(new LambdaQueryWrapper<FinanceRecord>()
            .eq(FinanceRecord::getDeleted, 0)
            .eq(FinanceRecord::getBankCardId, id));
        if (usedCount > 0) {
            throw new BusinessException("银行卡已被收支记录引用，不能解绑");
        }
        card.setDeleted(1);
        card.setIsDefault(0);
        card.setUpdatedAt(LocalDateTime.now());
        bankCardMapper.updateById(card);
        bankCardLogService.log(card, "UNBIND", null, null, "解绑银行卡");
        operationLogService.log("银行卡管理", "UNBIND", "/api/finance/bank-cards/" + id + "/unbind", "PUT", safeParam(card), 1);
    }

    @Transactional
    public BankCardVO setDefault(Long id) {
        FinanceBankCard card = requireCard(id);
        if (!Objects.equals(card.getStatus(), 1)) {
            throw new BusinessException("停用银行卡不能设置为默认");
        }
        clearDefaultCards(CurrentUserHolder.get());
        card.setIsDefault(1);
        card.setUpdatedAt(LocalDateTime.now());
        bankCardMapper.updateById(card);
        bankCardLogService.log(card, "SET_DEFAULT", null, null, "设置默认银行卡");
        operationLogService.log("银行卡管理", "SET_DEFAULT", "/api/finance/bank-cards/" + id + "/default", "PUT", safeParam(card), 1);
        return getById(id);
    }

    public FinanceBankCard requireAvailableCard(Long id) {
        FinanceBankCard card = requireCard(id);
        if (!Objects.equals(card.getStatus(), 1)) {
            throw new BusinessException("银行卡不存在或已停用");
        }
        return card;
    }

    public void applyRecordDelta(FinanceBankCard card, String recordType, BigDecimal amount) {
        card.setBalance(applyBalanceDelta(card.getBalance(), recordType, amount));
        card.setUpdatedAt(LocalDateTime.now());
        bankCardMapper.updateById(card);
    }

    public void rollbackRecordDelta(FinanceBankCard card, String recordType, BigDecimal amount) {
        String reverseType = Objects.equals(recordType, "INCOME") ? "EXPENSE" : "INCOME";
        applyRecordDelta(card, reverseType, amount);
    }

    public BankCardStatisticsVO statistics(Long id) {
        FinanceBankCard card = requireCard(id);
        CardTotals totals = calculateTotals(List.of(card.getId())).getOrDefault(card.getId(), CardTotals.empty());
        return new BankCardStatisticsVO(
            card.getId(),
            card.getCardName(),
            card.getBankName(),
            BankCardLogService.maskCardNo(card.getCardNoMasked()),
            defaultMoney(card.getInitialBalance()),
            defaultMoney(card.getBalance()),
            totals.totalIncome(),
            totals.totalExpense(),
            totals.recordCount()
        );
    }

    public List<BankCardBalanceTrendVO> balanceTrend(Long id) {
        FinanceBankCard card = requireCard(id);
        BigDecimal runningBalance = defaultMoney(card.getInitialBalance());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        List<BankCardBalanceTrendVO> result = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            LocalDateTime start = day.atStartOfDay();
            LocalDateTime end = day.atTime(23, 59, 59);
            List<FinanceRecord> records = recordMapper.selectList(new LambdaQueryWrapper<FinanceRecord>()
                .eq(FinanceRecord::getDeleted, 0)
                .eq(FinanceRecord::getBankCardId, id)
                .ge(FinanceRecord::getBusinessDate, start)
                .le(FinanceRecord::getBusinessDate, end));
            BigDecimal income = sum(records, "INCOME");
            BigDecimal expense = sum(records, "EXPENSE");
            runningBalance = runningBalance.add(income).subtract(expense);
            result.add(new BankCardBalanceTrendVO(formatter.format(day), income, expense, runningBalance));
        }
        return result;
    }

    public List<BankCardExpenseRankVO> expenseRank() {
        List<FinanceBankCard> cards = bankCardMapper.selectList(buildWrapper(new BankCardQueryRequest(), false));
        Map<Long, FinanceBankCard> cardMap = cards.stream().collect(Collectors.toMap(FinanceBankCard::getId, card -> card));
        return cards.stream()
            .map(card -> {
                BigDecimal expense = recordMapper.selectList(new LambdaQueryWrapper<FinanceRecord>()
                        .eq(FinanceRecord::getDeleted, 0)
                        .eq(FinanceRecord::getBankCardId, card.getId())
                        .eq(FinanceRecord::getRecordType, "EXPENSE"))
                    .stream()
                    .map(FinanceRecord::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                FinanceBankCard source = cardMap.get(card.getId());
                return new BankCardExpenseRankVO(
                    source.getId(),
                    source.getCardName(),
                    source.getBankName(),
                    BankCardLogService.maskCardNo(source.getCardNoMasked()),
                    expense
                );
            })
            .filter(item -> item.getExpenseAmount().compareTo(BigDecimal.ZERO) > 0)
            .sorted((a, b) -> b.getExpenseAmount().compareTo(a.getExpenseAmount()))
            .limit(8)
            .toList();
    }

    private LambdaQueryWrapper<FinanceBankCard> buildWrapper(BankCardQueryRequest request, boolean includeOrder) {
        LambdaQueryWrapper<FinanceBankCard> wrapper = new LambdaQueryWrapper<FinanceBankCard>()
            .eq(FinanceBankCard::getDeleted, 0);
        AuthUser currentUser = CurrentUserHolder.get();
        if (!isAdmin(currentUser)) {
            wrapper.eq(FinanceBankCard::getBindUserId, currentUser.getUserId());
        }
        if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
            wrapper.and(item -> item.like(FinanceBankCard::getCardName, request.getKeyword())
                .or()
                .like(FinanceBankCard::getBankName, request.getKeyword())
                .or()
                .like(FinanceBankCard::getHolderName, request.getKeyword())
                .or()
                .like(FinanceBankCard::getCardNoLast4, request.getKeyword()));
        }
        if (request.getAccountType() != null && !request.getAccountType().isBlank()) {
            wrapper.eq(FinanceBankCard::getAccountType, request.getAccountType());
        }
        if (request.getStatus() != null) {
            wrapper.eq(FinanceBankCard::getStatus, request.getStatus());
        }
        if (includeOrder) {
            wrapper.orderByDesc(FinanceBankCard::getIsDefault)
                .orderByDesc(FinanceBankCard::getCreatedAt)
                .orderByDesc(FinanceBankCard::getId);
        }
        return wrapper;
    }

    private FinanceBankCard requireCard(Long id) {
        FinanceBankCard card = bankCardMapper.selectById(id);
        if (card == null || !Objects.equals(card.getDeleted(), 0)) {
            throw new BusinessException("银行卡不存在");
        }
        assertCardPermission(card);
        return card;
    }

    private void assertCardPermission(FinanceBankCard card) {
        AuthUser currentUser = CurrentUserHolder.get();
        if (!isAdmin(currentUser) && !Objects.equals(currentUser.getUserId(), card.getCreatorId())) {
            throw new BusinessException("无权操作他人的银行卡");
        }
    }

    private boolean isAdmin(AuthUser currentUser) {
        return "SUPER_ADMIN".equals(currentUser.getRoleCode()) || "FINANCE_ADMIN".equals(currentUser.getRoleCode());
    }

    private void clearDefaultCards(AuthUser currentUser) {
        LambdaQueryWrapper<FinanceBankCard> wrapper = new LambdaQueryWrapper<FinanceBankCard>()
            .eq(FinanceBankCard::getDeleted, 0)
            .eq(FinanceBankCard::getIsDefault, 1);
        if (!isAdmin(currentUser)) {
            wrapper.eq(FinanceBankCard::getBindUserId, currentUser.getUserId());
        }
        bankCardMapper.selectList(wrapper).forEach(card -> {
            card.setIsDefault(0);
            card.setUpdatedAt(LocalDateTime.now());
            bankCardMapper.updateById(card);
        });
    }

    private void fillCard(FinanceBankCard card, BankCardSaveRequest request) {
        card.setCardName(request.getCardName());
        card.setBankName(request.getBankName());
        card.setCardNoMasked(BankCardLogService.maskCardNo(request.getCardNo()));
        card.setCardNoLast4(last4(request.getCardNo()));
        card.setHolderName(request.getHolderName());
        card.setAccountType(request.getAccountType());
        card.setIsDefault(Objects.equals(request.getIsDefault(), 1) ? 1 : 0);
        card.setStatus(request.getStatus());
        card.setRemark(request.getRemark());
    }

    private void resolveBindUser(FinanceBankCard card, Long bindUserId) {
        if (bindUserId == null) {
            card.setBindUserId(null);
            card.setBindUsername(null);
            card.setBindRealName(null);
            return;
        }
        SysUser user = userMapper.selectById(bindUserId);
        if (user == null || !Objects.equals(user.getDeleted(), 0) || !Objects.equals(user.getStatus(), 1)) {
            card.setBindUserId(null);
            card.setBindUsername(null);
            card.setBindRealName(null);
            return;
        }
        card.setBindUserId(user.getId());
        card.setBindUsername(user.getUsername());
        card.setBindRealName(user.getRealName());
    }

    private BigDecimal normalizeBalance(BigDecimal amount) {
        BigDecimal value = defaultMoney(amount);
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("初始余额不能为负数");
        }
        return value;
    }

    private void validateCardNo(String cardNo) {
        String digits = cardNo == null ? "" : cardNo.replaceAll("\\D", "");
        if (digits.length() < 4 || digits.length() > 30) {
            throw new BusinessException("银行卡号格式错误");
        }
    }

    private String last4(String cardNo) {
        String digits = cardNo.replaceAll("\\D", "");
        return digits.substring(digits.length() - 4);
    }

    private String safeParam(FinanceBankCard card) {
        return "id=" + card.getId() + ", cardName=" + card.getCardName() + ", cardNo=" + card.getCardNoMasked();
    }

    private BankCardVO toVO(FinanceBankCard card) {
        BankCardVO vo = new BankCardVO();
        vo.setId(card.getId());
        vo.setCardName(card.getCardName());
        vo.setBankName(card.getBankName());
        vo.setCardNoMasked(BankCardLogService.maskCardNo(card.getCardNoMasked()));
        vo.setCardNoLast4(card.getCardNoLast4());
        vo.setHolderName(card.getHolderName());
        vo.setAccountType(card.getAccountType());
        vo.setBindUserId(card.getBindUserId());
        vo.setBindUsername(card.getBindUsername());
        vo.setBindRealName(card.getBindRealName());
        vo.setInitialBalance(defaultMoney(card.getInitialBalance()));
        vo.setBalance(defaultMoney(card.getBalance()));
        CardTotals totals = calculateTotals(List.of(card.getId())).getOrDefault(card.getId(), CardTotals.empty());
        vo.setTotalIncome(totals.totalIncome());
        vo.setTotalExpense(totals.totalExpense());
        vo.setRecordCount(totals.recordCount());
        vo.setIsDefault(card.getIsDefault());
        vo.setStatus(card.getStatus());
        vo.setRemark(card.getRemark());
        vo.setCreatorId(card.getCreatorId());
        vo.setCreatorName(card.getCreatorName());
        vo.setCreatedAt(card.getCreatedAt());
        vo.setUpdatedAt(card.getUpdatedAt());
        return vo;
    }

    private Map<Long, CardTotals> calculateTotals(List<Long> cardIds) {
        if (cardIds == null || cardIds.isEmpty()) {
            return Map.of();
        }
        return cardIds.stream().collect(Collectors.toMap(id -> id, id -> {
            List<FinanceRecord> records = recordMapper.selectList(new LambdaQueryWrapper<FinanceRecord>()
                .eq(FinanceRecord::getDeleted, 0)
                .eq(FinanceRecord::getBankCardId, id));
            return new CardTotals(sum(records, "INCOME"), sum(records, "EXPENSE"), (long) records.size());
        }));
    }

    private BigDecimal sum(List<FinanceRecord> records, String type) {
        return records.stream()
            .filter(record -> Objects.equals(record.getRecordType(), type))
            .map(FinanceRecord::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal defaultMoney(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    public static BigDecimal applyBalanceDelta(BigDecimal currentBalance, String recordType, BigDecimal amount) {
        BigDecimal balance = currentBalance == null ? BigDecimal.ZERO : currentBalance;
        BigDecimal value = amount == null ? BigDecimal.ZERO : amount;
        BigDecimal next = Objects.equals(recordType, "INCOME") ? balance.add(value) : balance.subtract(value);
        if (next.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("银行卡余额不能为负数");
        }
        return next;
    }

    private record CardTotals(BigDecimal totalIncome, BigDecimal totalExpense, Long recordCount) {
        static CardTotals empty() {
            return new CardTotals(BigDecimal.ZERO, BigDecimal.ZERO, 0L);
        }
    }
}
