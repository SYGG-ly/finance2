package com.intern.finance.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DashboardVO {

    private StatisticsVO overview;
    private List<TrendPointVO> monthlyTrend;
    private List<CategoryRatioVO> expenseCategoryRatio;
    private List<TrendPointVO> recentSevenDays;
}
