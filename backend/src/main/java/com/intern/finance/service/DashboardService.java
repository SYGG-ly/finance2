package com.intern.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.intern.finance.dto.RecordQueryRequest;
import com.intern.finance.entity.FinanceCategory;
import com.intern.finance.entity.FinanceRecord;
import com.intern.finance.mapper.FinanceCategoryMapper;
import com.intern.finance.mapper.FinanceRecordMapper;
import com.intern.finance.security.AuthUser;
import com.intern.finance.security.CurrentUserHolder;
import com.intern.finance.vo.CategoryRatioVO;
import com.intern.finance.vo.DashboardVO;
import com.intern.finance.vo.TrendPointVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final FinanceRecordMapper recordMapper;
    private final FinanceCategoryMapper categoryMapper;
    private final RecordService recordService;

    public DashboardVO getDashboard() {
        return DashboardVO.builder()
            .overview(recordService.statistics(new RecordQueryRequest()))
            .monthlyTrend(buildMonthlyTrend())
            .expenseCategoryRatio(buildExpenseCategoryRatio())
            .recentSevenDays(buildRecentSevenDays())
            .build();
    }

    private List<TrendPointVO> buildMonthlyTrend() {
        List<TrendPointVO> list = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        for (int i = 5; i >= 0; i--) {
            YearMonth month = YearMonth.now().minusMonths(i);
            LocalDateTime start = month.atDay(1).atStartOfDay();
            LocalDateTime end = month.atEndOfMonth().atTime(23, 59, 59);
            list.add(new TrendPointVO(
                formatter.format(month),
                sumByTypeAndTime("INCOME", start, end),
                sumByTypeAndTime("EXPENSE", start, end)
            ));
        }
        return list;
    }

    private List<CategoryRatioVO> buildExpenseCategoryRatio() {
        Map<Long, String> categories = new HashMap<>();
        categoryMapper.selectList(new LambdaQueryWrapper<FinanceCategory>().eq(FinanceCategory::getDeleted, 0))
            .forEach(item -> categories.put(item.getId(), item.getCategoryName()));

        Map<String, BigDecimal> result = new HashMap<>();
        recordMapper.selectList(baseWrapper()
                .eq(FinanceRecord::getDeleted, 0)
                .eq(FinanceRecord::getRecordType, "EXPENSE"))
            .forEach(record -> result.merge(categories.getOrDefault(record.getCategoryId(), "未分类"), record.getAmount(), BigDecimal::add));

        return result.entrySet().stream()
            .map(entry -> new CategoryRatioVO(entry.getKey(), entry.getValue()))
            .sorted((a, b) -> b.getAmount().compareTo(a.getAmount()))
            .toList();
    }

    private List<TrendPointVO> buildRecentSevenDays() {
        List<TrendPointVO> list = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            LocalDateTime start = day.atStartOfDay();
            LocalDateTime end = day.atTime(23, 59, 59);
            list.add(new TrendPointVO(
                formatter.format(day),
                sumByTypeAndTime("INCOME", start, end),
                sumByTypeAndTime("EXPENSE", start, end)
            ));
        }
        return list;
    }

    private BigDecimal sumByTypeAndTime(String type, LocalDateTime start, LocalDateTime end) {
        return recordMapper.selectList(baseWrapper()
                .eq(FinanceRecord::getDeleted, 0)
                .eq(FinanceRecord::getRecordType, type)
                .ge(FinanceRecord::getBusinessDate, start)
                .le(FinanceRecord::getBusinessDate, end))
            .stream()
            .map(FinanceRecord::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private LambdaQueryWrapper<FinanceRecord> baseWrapper() {
        LambdaQueryWrapper<FinanceRecord> wrapper = new LambdaQueryWrapper<>();
        AuthUser currentUser = CurrentUserHolder.get();
        if (!"SUPER_ADMIN".equals(currentUser.getRoleCode()) && !"FINANCE_ADMIN".equals(currentUser.getRoleCode())) {
            wrapper.eq(FinanceRecord::getCreatorId, currentUser.getUserId());
        }
        return wrapper;
    }
}
