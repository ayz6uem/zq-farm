package com.zqfarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.dao.mapper.FarmMapper;
import com.zqfarm.entity.Farm;
import com.zqfarm.entity.dto.FarmDTO;
import com.zqfarm.entity.enums.FarmStatus;
import com.zqfarm.service.FarmService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FarmServiceImpl extends ServiceImpl<FarmMapper, Farm> implements FarmService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Farm registerFarm(FarmDTO farmDTO, Long ownerId) {
        Farm farm = new Farm();
        BeanUtil.copyProperties(farmDTO, farm);
        farm.setOwnerId(ownerId);
        farm.setStatus(FarmStatus.PENDING);

        if (farmDTO.getImageUrls() != null && !farmDTO.getImageUrls().isEmpty()) {
            farm.setImages(JSONUtil.toJsonStr(farmDTO.getImageUrls()));
        }

        this.save(farm);
        log.info("农场注册成功: farmId={}, name={}", farm.getId(), farm.getName());
        return farm;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "farm", key = "#farmId")
    public Farm updateFarm(Long farmId, FarmDTO farmDTO) {
        Farm existFarm = this.getById(farmId);
        if (existFarm == null) {
            throw BusinessException.of("农场不存在");
        }

        BeanUtil.copyProperties(farmDTO, existFarm, "id", "ownerId", "status", "createdAt");

        if (farmDTO.getImageUrls() != null) {
            existFarm.setImages(JSONUtil.toJsonStr(farmDTO.getImageUrls()));
        }

        this.updateById(existFarm);
        log.info("农场更新成功: farmId={}", farmId);
        return existFarm;
    }

    @Override
    @Cacheable(value = "farm", key = "#farmId")
    public Farm getFarmById(Long farmId) {
        Farm farm = this.getById(farmId);
        if (farm == null) {
            throw BusinessException.of(404, "农场不存在");
        }
        return farm;
    }

    @Override
    public Page<Farm> listFarms(int pageNum, int pageSize, String province, String city, FarmStatus status) {
        Page<Farm> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Farm> wrapper = new LambdaQueryWrapper<>();

        if (province != null && !province.isEmpty()) {
            wrapper.eq(Farm::getProvince, province);
        }
        if (city != null && !city.isEmpty()) {
            wrapper.eq(Farm::getCity, city);
        }
        if (status != null) {
            wrapper.eq(Farm::getStatus, status);
        }

        wrapper.orderByDesc(Farm::getCreatedAt);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "farm", key = "#farmId")
    public Farm approveFarm(Long farmId) {
        Farm farm = this.getById(farmId);
        if (farm == null) {
            throw BusinessException.of(404, "农场不存在");
        }

        if (!FarmStatus.PENDING.equals(farm.getStatus())) {
            throw BusinessException.of("该农场不在待审核状态");
        }

        farm.setStatus(FarmStatus.APPROVED);
        this.updateById(farm);
        log.info("农场审核通过: farmId={}", farmId);
        return farm;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = "farm", key = "#farmId")
    public Farm suspendFarm(Long farmId) {
        Farm farm = this.getById(farmId);
        if (farm == null) {
            throw BusinessException.of(404, "农场不存在");
        }

        if (FarmStatus.SUSPENDED.equals(farm.getStatus())) {
            throw BusinessException.of("该农场已暂停");
        }

        farm.setStatus(FarmStatus.SUSPENDED);
        this.updateById(farm);
        log.info("农场已暂停: farmId={}", farmId);
        return farm;
    }

    @Override
    public boolean isFarmOwner(Long farmId, Long userId) {
        Farm farm = this.getById(farmId);
        return farm != null && userId.equals(farm.getOwnerId());
    }

    public List<String> parseImages(String imagesJson) {
        if (imagesJson == null || imagesJson.isEmpty()) {
            return List.of();
        }
        return JSONUtil.toList(imagesJson, String.class);
    }
}
