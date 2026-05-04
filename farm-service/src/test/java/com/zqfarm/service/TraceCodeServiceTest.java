package com.zqfarm.service;

import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.dao.mapper.TraceCodeMapper;
import com.zqfarm.entity.TraceCode;
import com.zqfarm.service.impl.TraceCodeServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("溯源码服务测试")
class TraceCodeServiceTest {

    @Mock
    private TraceCodeMapper traceCodeMapper;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private TraceCodeServiceImpl traceCodeService;

    @Test
    @DisplayName("测试溯源码唯一性生成 - Redis SETNX 保证唯一性")
    void testGenerateUniqueCode() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any()))
            .thenReturn(true);
        when(traceCodeMapper.countByCode(anyString())).thenReturn(0);

        TraceCode traceCode = new TraceCode();
        traceCode.setProductId(1L);
        traceCode.setCode("TRACE20240101ABC001");

        when(traceCodeMapper.insert(any(TraceCode.class))).thenReturn(1);

        List<TraceCode> codes = traceCodeService.batchGenerate(1L, 1, "BATCH001");

        assertEquals(1, codes.size());
        assertNotNull(codes.get(0).getCode());
        assertTrue(codes.get(0).getCode().startsWith("TRACE"));
    }

    @Test
    @DisplayName("测试溯源码唯一性 - 冲突时重试")
    void testGenerateUniqueCodeWithConflict() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any()))
            .thenReturn(false)
            .thenReturn(true);
        when(traceCodeMapper.countByCode(anyString())).thenReturn(0);

        when(traceCodeMapper.insert(any(TraceCode.class))).thenReturn(1);

        List<TraceCode> codes = traceCodeService.batchGenerate(1L, 1, "BATCH001");

        assertEquals(1, codes.size());
        verify(valueOperations, atLeast(2)).setIfAbsent(anyString(), anyString(), anyLong(), any());
    }

    @Test
    @DisplayName("测试数据库唯一索引校验")
    void testDatabaseUniqueIndex() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any()))
            .thenReturn(true);
        when(traceCodeMapper.countByCode(anyString()))
            .thenReturn(1)
            .thenReturn(0);
        when(traceCodeMapper.insert(any(TraceCode.class))).thenReturn(1);

        List<TraceCode> codes = traceCodeService.batchGenerate(1L, 1, "BATCH001");

        assertEquals(1, codes.size());
        verify(traceCodeMapper, atLeast(2)).countByCode(anyString());
    }

    @Test
    @DisplayName("测试批量生成溯源码")
    void testBatchGenerate() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.setIfAbsent(anyString(), anyString(), anyLong(), any()))
            .thenReturn(true);
        when(traceCodeMapper.countByCode(anyString())).thenReturn(0);
        when(traceCodeMapper.insert(any(TraceCode.class))).thenReturn(1);

        int count = 10;
        List<TraceCode> codes = traceCodeService.batchGenerate(1L, count, "BATCH001");

        assertEquals(count, codes.size());
        codes.forEach(code -> {
            assertNotNull(code.getCode());
            assertEquals("BATCH001", code.getBatchNo());
            assertEquals(1L, code.getProductId());
        });
    }

    @Test
    @DisplayName("测试根据溯源码查询")
    void testGetByCode() {
        String testCode = "TRACE20240101ABC001";
        TraceCode expectedCode = new TraceCode();
        expectedCode.setCode(testCode);
        expectedCode.setProductId(1L);
        expectedCode.setBatchNo("BATCH001");

        when(traceCodeMapper.selectByCode(testCode)).thenReturn(expectedCode);

        TraceCode actualCode = traceCodeService.getByCode(testCode);

        assertNotNull(actualCode);
        assertEquals(testCode, actualCode.getCode());
        assertEquals(1L, actualCode.getProductId());
    }

    @Test
    @DisplayName("测试查询不存在的溯源码")
    void testGetByNonExistentCode() {
        String testCode = "NONEXISTENT001";
        when(traceCodeMapper.selectByCode(testCode)).thenReturn(null);

        assertThrows(BusinessException.class, () -> traceCodeService.getByCode(testCode));
    }
}
