package com.zqfarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.common.util.QRCodeUtil;
import com.zqfarm.dao.mapper.*;
import com.zqfarm.entity.*;
import com.zqfarm.entity.dto.TraceDTO;
import com.zqfarm.service.TraceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraceServiceImpl implements TraceService {

    private final TraceCodeMapper traceCodeMapper;
    private final ProductMapper productMapper;
    private final FarmMapper farmMapper;
    private final ProductionRecordMapper productionRecordMapper;
    private final QualityTestMapper qualityTestMapper;
    private final CustomerOrderMapper customerOrderMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${farm.trace.base-url:https://farm.zq.com}")
    private String baseUrl;

    private static final String TRACE_QUERY_PREFIX = "farm:trace:query:";

    @Override
    public TraceDTO getTraceInfo(String traceCode) {
        log.info("开始查询溯源信息: traceCode={}", traceCode);

        TraceCode traceCodeEntity = traceCodeMapper.findByCode(traceCode)
                .orElseThrow(() -> BusinessException.of(404, "溯源码不存在"));

        Product product = productMapper.selectById(traceCodeEntity.getProductId());
        if (product == null) {
            throw BusinessException.of(404, "产品不存在");
        }

        Farm farm = farmMapper.selectById(product.getFarmId());
        if (farm == null) {
            throw BusinessException.of(404, "农场不存在");
        }

        List<ProductionRecord> productionRecords = productionRecordMapper.selectList(
                new LambdaQueryWrapper<ProductionRecord>()
                        .eq(ProductionRecord::getProductId, product.getId())
                        .orderByAsc(ProductionRecord::getRecordDate)
        );

        List<QualityTest> qualityTests = qualityTestMapper.selectList(
                new LambdaQueryWrapper<QualityTest>()
                        .eq(QualityTest::getProductId, product.getId())
                        .orderByDesc(QualityTest::getTestedAt)
        );

        TraceDTO traceDTO = new TraceDTO();
        traceDTO.setTraceCode(traceCode);
        traceDTO.setQueryTime(LocalDateTime.now());

        TraceDTO.ProductInfo productInfo = buildProductInfo(product, traceCodeEntity);
        traceDTO.setProduct(productInfo);

        TraceDTO.FarmInfo farmInfo = buildFarmInfo(farm);
        traceDTO.setFarm(farmInfo);

        List<TraceDTO.ProductionRecordInfo> recordInfos = buildProductionRecords(productionRecords);
        traceDTO.setProductionRecords(recordInfos);

        List<TraceDTO.QualityTestInfo> testInfos = buildQualityTests(qualityTests);
        traceDTO.setQualityTests(testInfos);

        traceDTO.setTimeline(buildTimeline(product, farm, productionRecords, qualityTests));

        log.info("溯源信息查询完成: traceCode={}", traceCode);
        return traceDTO;
    }

    @Override
    public List<TraceDTO.TimelineItem> getTraceTimeline(String traceCode) {
        TraceDTO traceDTO = getTraceInfo(traceCode);
        return traceDTO.getTimeline();
    }

    @Override
    public void recordTraceQuery(String traceCode, String ip) {
        String key = TRACE_QUERY_PREFIX + traceCode + ":" + ip + ":" + System.currentTimeMillis();
        redisTemplate.opsForValue().set(key, 1, 7, TimeUnit.DAYS);

        String dailyKey = TRACE_QUERY_PREFIX + "daily:" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));
        redisTemplate.opsForValue().increment(dailyKey);

        log.info("记录溯源查询: traceCode={}, ip={}", traceCode, ip);
    }

    private TraceDTO.ProductInfo buildProductInfo(Product product, TraceCode traceCode) {
        TraceDTO.ProductInfo info = new TraceDTO.ProductInfo();
        BeanUtil.copyProperties(product, info);

        if (StringUtils.isNotBlank(product.getImages())) {
            info.setImages(JSONUtil.toList(product.getImages(), String.class));
        }

        if (product.getCategory() != null) {
            info.setCategory(product.getCategory().getDescription());
        }

        if (product.getUnit() != null) {
            info.setUnit(product.getUnit().getDescription());
        }

        info.setBatchNo(traceCode.getBatchNo());
        return info;
    }

    private TraceDTO.FarmInfo buildFarmInfo(Farm farm) {
        TraceDTO.FarmInfo info = new TraceDTO.FarmInfo();
        BeanUtil.copyProperties(farm, info);

        if (StringUtils.isNotBlank(farm.getImages())) {
            info.setImages(JSONUtil.toList(farm.getImages(), String.class));
        }

        if (farm.getFarmType() != null) {
            info.setFarmType(farm.getFarmType().getDescription());
        }

        if (farm.getCertification() != null) {
            info.setCertification(farm.getCertification().getDescription());
        }

        return info;
    }

    private List<TraceDTO.ProductionRecordInfo> buildProductionRecords(List<ProductionRecord> records) {
        List<TraceDTO.ProductionRecordInfo> infos = new ArrayList<>();
        for (ProductionRecord record : records) {
            TraceDTO.ProductionRecordInfo info = new TraceDTO.ProductionRecordInfo();
            BeanUtil.copyProperties(record, info);

            if (StringUtils.isNotBlank(record.getImages())) {
                info.setImages(JSONUtil.toList(record.getImages(), String.class));
            }

            if (record.getStage() != null) {
                info.setStage(record.getStage().getDescription());
            }

            infos.add(info);
        }
        return infos;
    }

    private List<TraceDTO.QualityTestInfo> buildQualityTests(List<QualityTest> tests) {
        List<TraceDTO.QualityTestInfo> infos = new ArrayList<>();
        for (QualityTest test : tests) {
            TraceDTO.QualityTestInfo info = new TraceDTO.QualityTestInfo();
            BeanUtil.copyProperties(test, info);

            if (test.getTestType() != null) {
                info.setTestType(test.getTestType().getDescription());
            }

            if (test.getOverallResult() != null) {
                info.setOverallResult(test.getOverallResult().getDescription());
            }

            infos.add(info);
        }
        return infos;
    }

    private List<TraceDTO.TimelineItem> buildTimeline(Product product, Farm farm,
                                                        List<ProductionRecord> productionRecords,
                                                        List<QualityTest> qualityTests) {
        List<TraceDTO.TimelineItem> timeline = new ArrayList<>();

        if (product.getPlantingDate() != null) {
            TraceDTO.TimelineItem item = new TraceDTO.TimelineItem();
            item.setTime(product.getPlantingDate().atStartOfDay(ZoneId.systemDefault()).toLocalDateTime());
            item.setType("种植");
            item.setDescription("开始种植/养殖");
            item.setSort(1);
            timeline.add(item);
        }

        int sort = 10;
        for (ProductionRecord record : productionRecords) {
            TraceDTO.TimelineItem item = new TraceDTO.TimelineItem();
            item.setTime(record.getRecordDate().atStartOfDay(ZoneId.systemDefault()).toLocalDateTime());
            item.setType(record.getStage() != null ? record.getStage().getDescription() : "生产记录");
            item.setDescription(record.getDescription());
            if (StringUtils.isNotBlank(record.getImages())) {
                item.setImages(JSONUtil.toList(record.getImages(), String.class));
            }
            item.setSort(++sort);
            timeline.add(item);
        }

        for (QualityTest test : qualityTests) {
            TraceDTO.TimelineItem item = new TraceDTO.TimelineItem();
            item.setTime(test.getTestedAt());
            item.setType("质检报告");
            String result = test.getOverallResult() != null ? test.getOverallResult().getDescription() : "";
            item.setDescription("检测类型: " + (test.getTestType() != null ? test.getTestType().getDescription() : "") +
                    ", 检测结果: " + result);
            item.setSort(++sort);
            timeline.add(item);
        }

        if (product.getHarvestDate() != null) {
            TraceDTO.TimelineItem item = new TraceDTO.TimelineItem();
            item.setTime(product.getHarvestDate().atStartOfDay(ZoneId.systemDefault()).toLocalDateTime());
            item.setType("收获");
            item.setDescription("产品收获完成");
            item.setSort(100);
            timeline.add(item);
        }

        timeline.sort(Comparator.comparing(TraceDTO.TimelineItem::getTime));
        return timeline;
    }
}
