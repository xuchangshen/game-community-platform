package com.gamecommunity.vo;

import java.util.List;

public record DashboardVO(
        long userCount,
        long gameCount,
        long newsCount,
        long guideCount,
        long postCount,
        long commentCount,
        long todayUsers,
        long pendingAudits,
        List<TrendPoint> userTrend,
        List<TrendPoint> postTrend,
        List<TrendPoint> newsTrend,
        List<NameCount> gameCategoryDistribution,
        List<NameCount> sectionDistribution) {

    public record TrendPoint(String date, long value) {
    }

    public record NameCount(String name, long value) {
    }
}
