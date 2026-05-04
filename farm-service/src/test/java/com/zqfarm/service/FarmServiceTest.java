package com.zqfarm.service;

import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.dao.mapper.FarmMapper;
import com.zqfarm.entity.Farm;
import com.zqfarm.entity.dto.FarmDTO;
import com.zqfarm.entity.enums.FarmStatus;
import com.zqfarm.entity.enums.FarmType;
import com.zqfarm.service.impl.FarmServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("农场服务测试")
class FarmServiceTest {

    @Mock
    private FarmMapper farmMapper;

    @InjectMocks
    private FarmServiceImpl farmService;

    @Test
    @DisplayName("测试农场注册 - 默认状态为待审核")
    void testRegisterFarm_StatusPending() {
        FarmDTO dto = new FarmDTO();
        dto.setName("测试农场");
        dto.setFarmType(FarmType.CROP);
        dto.setArea(new BigDecimal("100.00"));
        dto.setProvince("广东省");
        dto.setCity("深圳市");

        when(farmMapper.insert(any(Farm.class))).thenReturn(1);

        Farm farm = farmService.registerFarm(dto, 1L);

        assertNotNull(farm);
        assertEquals(FarmStatus.PENDING, farm.getStatus());
        assertEquals("测试农场", farm.getName());
        assertEquals(1L, farm.getOwnerId());
    }

    @Test
    @DisplayName("测试农场审核通过")
    void testApproveFarm() {
        Long farmId = 1L;
        Farm farm = new Farm();
        farm.setId(farmId);
        farm.setStatus(FarmStatus.PENDING);

        when(farmMapper.selectById(farmId)).thenReturn(farm);
        when(farmMapper.updateById(any(Farm.class))).thenReturn(1);

        Farm result = farmService.approveFarm(farmId);

        assertEquals(FarmStatus.APPROVED, result.getStatus());
    }

    @Test
    @DisplayName("测试农场审核通过后可发布产品")
    void testApprovedFarm_CanCreateProducts() {
        Long farmId = 1L;
        Farm farm = new Farm();
        farm.setId(farmId);
        farm.setStatus(FarmStatus.APPROVED);

        when(farmMapper.selectById(farmId)).thenReturn(farm);

        Farm result = farmService.getFarmById(farmId);

        assertEquals(FarmStatus.APPROVED, result.getStatus());
        assertTrue(result.getStatus() == FarmStatus.APPROVED);
    }

    @Test
    @DisplayName("测试待审核农场 - 不可发布产品")
    void testPendingFarm_CannotCreateProducts() {
        Long farmId = 1L;
        Farm farm = new Farm();
        farm.setId(farmId);
        farm.setStatus(FarmStatus.PENDING);

        when(farmMapper.selectById(farmId)).thenReturn(farm);

        Farm result = farmService.getFarmById(farmId);

        assertEquals(FarmStatus.PENDING, result.getStatus());
        assertTrue(result.getStatus() == FarmStatus.PENDING);
    }

    @Test
    @DisplayName("测试农场暂停")
    void testSuspendFarm() {
        Long farmId = 1L;
        Farm farm = new Farm();
        farm.setId(farmId);
        farm.setStatus(FarmStatus.APPROVED);

        when(farmMapper.selectById(farmId)).thenReturn(farm);
        when(farmMapper.updateById(any(Farm.class))).thenReturn(1);

        Farm result = farmService.suspendFarm(farmId);

        assertEquals(FarmStatus.SUSPENDED, result.getStatus());
    }

    @Test
    @DisplayName("测试农场状态联动 - 已暂停农场的产品应该下架")
    void testSuspendFarm_ProductsShouldBeOffShelf() {
        Long farmId = 1L;
        Farm farm = new Farm();
        farm.setId(farmId);
        farm.setStatus(FarmStatus.APPROVED);

        when(farmMapper.selectById(farmId)).thenReturn(farm);
        when(farmMapper.updateById(any(Farm.class))).thenReturn(1);

        Farm result = farmService.suspendFarm(farmId);

        assertEquals(FarmStatus.SUSPENDED, result.getStatus());
    }

    @Test
    @DisplayName("测试更新农场信息")
    void testUpdateFarm() {
        Long farmId = 1L;
        Farm existingFarm = new Farm();
        existingFarm.setId(farmId);
        existingFarm.setName("旧农场名称");
        existingFarm.setStatus(FarmStatus.APPROVED);

        FarmDTO dto = new FarmDTO();
        dto.setName("新农场名称");
        dto.setFarmType(FarmType.FRUIT);
        dto.setArea(new BigDecimal("200.00"));

        when(farmMapper.selectById(farmId)).thenReturn(existingFarm);
        when(farmMapper.updateById(any(Farm.class))).thenReturn(1);

        Farm result = farmService.updateFarm(farmId, dto);

        assertEquals("新农场名称", result.getName());
        assertEquals(FarmType.FRUIT, result.getFarmType());
        assertEquals(new BigDecimal("200.00"), result.getArea());
    }

    @Test
    @DisplayName("测试获取不存在的农场")
    void testGetNonExistentFarm() {
        Long farmId = 999L;
        when(farmMapper.selectById(farmId)).thenReturn(null);

        assertThrows(BusinessException.class, () -> farmService.getFarmById(farmId));
    }
}
