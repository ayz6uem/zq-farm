package com.zqfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zqfarm.dao.mapper.*;
import com.zqfarm.entity.*;
import com.zqfarm.entity.enums.FarmStatus;
import com.zqfarm.entity.enums.OrderStatus;
import com.zqfarm.entity.enums.ProductStatus;
import com.zqfarm.service.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final ProductMapper productMapper;
    private final FarmMapper farmMapper;
    private final CustomerOrderMapper customerOrderMapper;
    private final ProductionRecordMapper productionRecordMapper;
    private final QualityTestMapper qualityTestMapper;
    private final TraceCodeMapper traceCodeMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String TRACE_QUERY_PREFIX = "farm:trace:query:daily:";

    @Override
    public List<Map<String, Object>> getProductSalesRanking(int limit) {
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .orderByDesc(Product::getSoldQuantity)
                        .last("LIMIT " + limit)
        );

        return products.stream()
                .map(p -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("productId", p.getId());
                    map.put("productName", p.getName());
                    map.put("farmId", p.getFarmId());
                    map.put("soldQuantity", p.getSoldQuantity());
                    map.put("price", p.getPrice());
                    map.put("totalSales", p.getPrice() != null && p.getSoldQuantity() != null
                            ? p.getPrice().multiply(BigDecimal.valueOf(p.getSoldQuantity()))
                            : BigDecimal.ZERO);
                    return map;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getFarmSalesRanking(int limit) {
        List<Map<String, Object>> result = new ArrayList<>();

        List<Farm> farms = farmMapper.selectList(
                new LambdaQueryWrapper<Farm>()
                        .eq(Farm::getStatus, FarmStatus.APPROVED)
        );

        for (Farm farm : farms) {
            List<Product> products = productMapper.selectList(
                    new LambdaQueryWrapper<Product>()
                            .eq(Product::getFarmId, farm.getId())
            );

            int totalSold = products.stream()
                    .mapToInt(p -> p.getSoldQuantity() != null ? p.getSoldQuantity() : 0)
                    .sum();

            BigDecimal totalSales = products.stream()
                    .map(p -> p.getPrice() != null && p.getSoldQuantity() != null
                            ? p.getPrice().multiply(BigDecimal.valueOf(p.getSoldQuantity()))
                            : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> map = new LinkedHashMap<>();
            map.put("farmId", farm.getId());
            map.put("farmName", farm.getName());
            map.put("farmType", farm.getFarmType() != null ? farm.getFarmType().getDescription() : null);
            map.put("province", farm.getProvince());
            map.put("city", farm.getCity());
            map.put("totalSold", totalSold);
            map.put("totalSales", totalSales);
            result.add(map);
        }

        result.sort((a, b) -> {
            BigDecimal salesA = (BigDecimal) a.get("totalSales");
            BigDecimal salesB = (BigDecimal) b.get("totalSales");
            return salesB.compareTo(salesA);
        });

        return result.stream().limit(limit).collect(Collectors.toList());
    }

    @Override
    public long getTraceQueryCount() {
        Set<String> keys = redisTemplate.keys(TRACE_QUERY_PREFIX + "*");
        if (keys == null) {
            return 0;
        }
        return keys.stream()
                .mapToLong(key -> {
                    Object value = redisTemplate.opsForValue().get(key);
                    return value != null ? ((Number) value).longValue() : 0;
                })
                .sum();
    }

    @Override
    public long getTraceQueryCountByDate(String date) {
        String key = TRACE_QUERY_PREFIX + date;
        Object value = redisTemplate.opsForValue().get(key);
        return value != null ? ((Number) value).longValue() : 0;
    }

    @Override
    public Map<String, Long> getCategoryDistribution() {
        Map<String, Long> distribution = new LinkedHashMap<>();

        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getStatus, ProductStatus.ON_SALE)
        );

        for (Product product : products) {
            String category = product.getCategory() != null
                    ? product.getCategory().getDescription()
                    : "其他";
            distribution.merge(category, 1L, Long::sum);
        }

        return distribution;
    }

    @Override
    public Map<String, Object> getOverallStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("totalFarms", getTotalFarms());
        stats.put("approvedFarms", farmMapper.selectCount(
                new LambdaQueryWrapper<Farm>().eq(Farm::getStatus, FarmStatus.APPROVED)
        ));
        stats.put("pendingFarms", farmMapper.selectCount(
                new LambdaQueryWrapper<Farm>().eq(Farm::getStatus, FarmStatus.PENDING)
        ));

        stats.put("totalProducts", getTotalProducts());
        stats.put("onSaleProducts", productMapper.selectCount(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, ProductStatus.ON_SALE)
        ));

        stats.put("totalOrders", getTotalOrders());
        stats.put("totalSales", getTotalSales());

        stats.put("totalTraceCodes", traceCodeMapper.selectCount(null));
        stats.put("traceQueryCount", getTraceQueryCount());

        return stats;
    }

    @Override
    public long getTotalOrders() {
        return customerOrderMapper.selectCount(null);
    }

    @Override
    public long getTotalProducts() {
        return productMapper.selectCount(null);
    }

    @Override
    public long getTotalFarms() {
        return farmMapper.selectCount(null);
    }

    @Override
    public BigDecimal getTotalSales() {
        List<CustomerOrder> orders = customerOrderMapper.selectList(
                new LambdaQueryWrapper<CustomerOrder>()
                        .in(CustomerOrder::getStatus,
                                OrderStatus.CONFIRMED,
                                OrderStatus.PACKING,
                                OrderStatus.SHIPPED,
                                OrderStatus.DELIVERED)
        );

        return orders.stream()
                .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
