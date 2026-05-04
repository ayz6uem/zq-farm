package com.zqfarm.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface StatsService {

    List<Map<String, Object>> getProductSalesRanking(int limit);

    List<Map<String, Object>> getFarmSalesRanking(int limit);

    long getTraceQueryCount();

    long getTraceQueryCountByDate(String date);

    Map<String, Long> getCategoryDistribution();

    Map<String, Object> getOverallStats();

    long getTotalOrders();

    long getTotalProducts();

    long getTotalFarms();

    BigDecimal getTotalSales();
}
