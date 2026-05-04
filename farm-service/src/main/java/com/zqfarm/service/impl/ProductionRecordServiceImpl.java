package com.zqfarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.dao.mapper.ProductMapper;
import com.zqfarm.dao.mapper.ProductionRecordMapper;
import com.zqfarm.entity.Product;
import com.zqfarm.entity.ProductionRecord;
import com.zqfarm.entity.dto.ProductionRecordDTO;
import com.zqfarm.service.ProductionRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductionRecordServiceImpl extends ServiceImpl<ProductionRecordMapper, ProductionRecord> implements ProductionRecordService {

    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductionRecord createRecord(Long productId, ProductionRecordDTO dto) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw BusinessException.of(404, "产品不存在");
        }

        ProductionRecord record = new ProductionRecord();
        BeanUtil.copyProperties(dto, record);
        record.setProductId(productId);

        if (dto.getImageUrls() != null && !dto.getImageUrls().isEmpty()) {
            record.setImages(JSONUtil.toJsonStr(dto.getImageUrls()));
        }

        if (dto.getInputs() != null && !dto.getInputs().isEmpty()) {
            record.setInputs(JSONUtil.toJsonStr(dto.getInputs()));
        }

        this.save(record);
        log.info("创建生产记录成功: productId={}, recordId={}", productId, record.getId());
        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProductionRecord updateRecord(Long recordId, ProductionRecordDTO dto) {
        ProductionRecord existRecord = this.getById(recordId);
        if (existRecord == null) {
            throw BusinessException.of(404, "生产记录不存在");
        }

        BeanUtil.copyProperties(dto, existRecord, "id", "productId", "createdAt");

        if (dto.getImageUrls() != null) {
            existRecord.setImages(JSONUtil.toJsonStr(dto.getImageUrls()));
        }

        if (dto.getInputs() != null) {
            existRecord.setInputs(JSONUtil.toJsonStr(dto.getInputs()));
        }

        this.updateById(existRecord);
        log.info("更新生产记录成功: recordId={}", recordId);
        return existRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Long recordId) {
        ProductionRecord record = this.getById(recordId);
        if (record == null) {
            throw BusinessException.of(404, "生产记录不存在");
        }

        this.removeById(recordId);
        log.info("删除生产记录成功: recordId={}", recordId);
    }

    @Override
    public ProductionRecord getRecordById(Long recordId) {
        ProductionRecord record = this.getById(recordId);
        if (record == null) {
            throw BusinessException.of(404, "生产记录不存在");
        }
        return record;
    }

    @Override
    public Page<ProductionRecord> getRecordsByProduct(Long productId, int pageNum, int pageSize) {
        Page<ProductionRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ProductionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductionRecord::getProductId, productId)
                .orderByAsc(ProductionRecord::getRecordDate);
        return this.page(page, wrapper);
    }

    @Override
    public List<ProductionRecord> getAllRecordsByProduct(Long productId) {
        return this.list(new LambdaQueryWrapper<ProductionRecord>()
                .eq(ProductionRecord::getProductId, productId)
                .orderByAsc(ProductionRecord::getRecordDate));
    }
}
