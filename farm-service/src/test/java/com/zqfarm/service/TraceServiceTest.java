package com.zqfarm.service;

import com.zqfarm.dao.mapper.*;
import com.zqfarm.entity.*;
import com.zqfarm.entity.dto.TraceDTO;
import com.zqfarm.entity.enums.*;
import com.zqfarm.service.impl.TraceServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("溯源查询服务测试")
class TraceServiceTest {

    @Mock
    private TraceCodeMapper traceCodeMapper;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private FarmMapper farmMapper;

    @Mock
    private ProductionRecordMapper productionRecordMapper;

    @Mock
    private QualityTestMapper qualityTestMapper;

    @InjectMocks
    private TraceServiceImpl traceService;

    @Test
    @DisplayName("测试溯源全链路查询")
    void testGetTraceInfo_FullChain() {
        String traceCode = "TRACE20240101ABC001";
        Long productId = 1L;
        Long farmId = 1L;

        TraceCode code = new TraceCode();
        code.setCode(traceCode);
        code.setProductId(productId);
        code.setBatchNo("BATCH001");
        code.setCreatedAt(LocalDateTime.now());

        Product product = new Product();
        product.setId(productId);
        product.setFarmId(farmId);
        product.setName("有机苹果");
        product.setCategory(ProductCategory.FRUIT);
        product.setVariety("红富士");
        product.setPrice(new BigDecimal("15.80"));
        product.setUnit(Unit.KG);
        product.setOrigin("陕西省洛川县");
        product.setPlantingDate(LocalDate.of(2024, 3, 15));
        product.setHarvestDate(LocalDate.of(2024, 10, 20));
        product.setStatus(ProductStatus.ON_SALE);

        Farm farm = new Farm();
        farm.setId(farmId);
        farm.setName("洛川有机农场");
        farm.setFarmType(FarmType.FRUIT);
        farm.setCertification(Certification.ORGANIC);
        farm.setCertificationNo("ORG-2024-001");
        farm.setProvince("陕西省");
        farm.setCity("延安市");
        farm.setStatus(FarmStatus.APPROVED);

        ProductionRecord record1 = new ProductionRecord();
        record1.setId(1L);
        record1.setProductId(productId);
        record1.setStage(ProductionStage.PLANTING);
        record1.setDescription("幼苗移栽");
        record1.setRecordDate(LocalDate.of(2024, 3, 15));
        record1.setOperatorName("李农");
        record1.setWeather("晴天，18-25℃");

        ProductionRecord record2 = new ProductionRecord();
        record2.setId(2L);
        record2.setProductId(productId);
        record2.setStage(ProductionStage.HARVESTING);
        record2.setDescription("果实成熟采收");
        record2.setRecordDate(LocalDate.of(2024, 10, 20));
        record2.setOperatorName("王农");
        record2.setWeather("多云，15-22℃");

        QualityTest test = new QualityTest();
        test.setId(1L);
        test.setProductId(productId);
        test.setTestType(TestType.PESTICIDE_RESIDUE);
        test.setOverallResult(OverallResult.PASSED);
        test.setTestedBy("陕西省农产品质量检测中心");
        test.setTestedAt(LocalDateTime.of(2024, 10, 22, 10, 0));

        when(traceCodeMapper.selectByCode(traceCode)).thenReturn(code);
        when(productMapper.selectById(productId)).thenReturn(product);
        when(farmMapper.selectById(farmId)).thenReturn(farm);
        when(productionRecordMapper.selectByProductId(productId)).thenReturn(List.of(record1, record2));
        when(qualityTestMapper.selectByProductId(productId)).thenReturn(List.of(test));

        TraceDTO result = traceService.getTraceInfo(traceCode);

        assertNotNull(result);
        assertEquals(traceCode, result.getTraceCode());
        assertEquals("BATCH001", result.getBatchNo());
        assertNotNull(result.getProduct());
        assertNotNull(result.getFarm());
        assertEquals(2, result.getProductionRecords().size());
        assertEquals(1, result.getQualityTests().size());

        assertEquals("有机苹果", result.getProduct().getName());
        assertEquals("洛川有机农场", result.getFarm().getName());
        assertEquals(Certification.ORGANIC, result.getFarm().getCertification());
    }

    @Test
    @DisplayName("测试溯源时间线")
    void testGetTraceTimeline() {
        String traceCode = "TRACE20240101ABC001";
        Long productId = 1L;
        Long farmId = 1L;

        TraceCode code = new TraceCode();
        code.setCode(traceCode);
        code.setProductId(productId);

        Product product = new Product();
        product.setId(productId);
        product.setFarmId(farmId);
        product.setPlantingDate(LocalDate.of(2024, 3, 15));
        product.setHarvestDate(LocalDate.of(2024, 10, 20));

        Farm farm = new Farm();
        farm.setId(farmId);
        farm.setName("测试农场");
        farm.setStatus(FarmStatus.APPROVED);

        ProductionRecord record = new ProductionRecord();
        record.setId(1L);
        record.setProductId(productId);
        record.setStage(ProductionStage.FERTILIZING);
        record.setDescription("施加有机肥");
        record.setRecordDate(LocalDate.of(2024, 5, 10));
        record.setInputs("[{\"name\":\"有机复合肥\",\"quantity\":\"50kg/亩\"}]");

        QualityTest test = new QualityTest();
        test.setId(1L);
        test.setProductId(productId);
        test.setTestType(TestType.PESTICIDE_RESIDUE);
        test.setOverallResult(OverallResult.PASSED);
        test.setTestedAt(LocalDateTime.of(2024, 10, 22, 10, 0));

        when(traceCodeMapper.selectByCode(traceCode)).thenReturn(code);
        when(productMapper.selectById(productId)).thenReturn(product);
        when(farmMapper.selectById(farmId)).thenReturn(farm);
        when(productionRecordMapper.selectByProductId(productId)).thenReturn(List.of(record));
        when(qualityTestMapper.selectByProductId(productId)).thenReturn(List.of(test));

        List<TraceDTO.TimelineItem> timeline = traceService.getTraceTimeline(traceCode);

        assertFalse(timeline.isEmpty());

        List<TraceDTO.TimelineItem> plantingItems = timeline.stream()
            .filter(item -> "PLANTING".equals(item.getType()))
            .toList();
        assertFalse(plantingItems.isEmpty());

        List<TraceDTO.TimelineItem> testItems = timeline.stream()
            .filter(item -> "QUALITY_TEST".equals(item.getType()))
            .toList();
        assertFalse(testItems.isEmpty());
    }

    @Test
    @DisplayName("测试查询不存在的溯源码")
    void testGetTraceInfo_NonExistentCode() {
        String traceCode = "NONEXISTENT001";
        when(traceCodeMapper.selectByCode(traceCode)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> traceService.getTraceInfo(traceCode));
    }

    @Test
    @DisplayName("测试溯源查询记录")
    void testRecordTraceQuery() {
        String traceCode = "TRACE20240101ABC001";
        String ip = "192.168.1.100";

        TraceCode code = new TraceCode();
        code.setCode(traceCode);
        code.setProductId(1L);

        Product product = new Product();
        product.setId(1L);
        product.setFarmId(1L);

        Farm farm = new Farm();
        farm.setId(1L);
        farm.setName("测试农场");
        farm.setStatus(FarmStatus.APPROVED);

        when(traceCodeMapper.selectByCode(traceCode)).thenReturn(code);
        when(productMapper.selectById(1L)).thenReturn(product);
        when(farmMapper.selectById(1L)).thenReturn(farm);
        when(productionRecordMapper.selectByProductId(1L)).thenReturn(List.of());
        when(qualityTestMapper.selectByProductId(1L)).thenReturn(List.of());

        traceService.recordTraceQuery(traceCode, ip);

        verify(traceCodeMapper, never()).insert(any());
    }
}
