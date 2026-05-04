package com.zqfarm.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.dao.mapper.ProductMapper;
import com.zqfarm.dao.mapper.QualityTestMapper;
import com.zqfarm.entity.Product;
import com.zqfarm.entity.QualityTest;
import com.zqfarm.entity.dto.QualityTestDTO;
import com.zqfarm.service.QualityTestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class QualityTestServiceImpl extends ServiceImpl<QualityTestMapper, QualityTest> implements QualityTestService {

    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public QualityTest createTest(Long productId, QualityTestDTO dto) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw BusinessException.of(404, "产品不存在");
        }

        QualityTest test = new QualityTest();
        BeanUtil.copyProperties(dto, test);
        test.setProductId(productId);
        test.setTestedAt(dto.getTestedAt() != null ? dto.getTestedAt() : LocalDateTime.now());

        if (dto.getTestItems() != null && !dto.getTestItems().isEmpty()) {
            test.setTestItems(JSONUtil.toJsonStr(dto.getTestItems()));
        }

        this.save(test);
        log.info("创建质检报告成功: productId={}, testId={}", productId, test.getId());
        return test;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public QualityTest updateTest(Long testId, QualityTestDTO dto) {
        QualityTest existTest = this.getById(testId);
        if (existTest == null) {
            throw BusinessException.of(404, "质检报告不存在");
        }

        BeanUtil.copyProperties(dto, existTest, "id", "productId", "createdAt");

        if (dto.getTestItems() != null) {
            existTest.setTestItems(JSONUtil.toJsonStr(dto.getTestItems()));
        }

        this.updateById(existTest);
        log.info("更新质检报告成功: testId={}", testId);
        return existTest;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTest(Long testId) {
        QualityTest test = this.getById(testId);
        if (test == null) {
            throw BusinessException.of(404, "质检报告不存在");
        }

        this.removeById(testId);
        log.info("删除质检报告成功: testId={}", testId);
    }

    @Override
    public QualityTest getTestById(Long testId) {
        QualityTest test = this.getById(testId);
        if (test == null) {
            throw BusinessException.of(404, "质检报告不存在");
        }
        return test;
    }

    @Override
    public Page<QualityTest> getTestsByProduct(Long productId, int pageNum, int pageSize) {
        Page<QualityTest> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<QualityTest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualityTest::getProductId, productId)
                .orderByDesc(QualityTest::getTestedAt);
        return this.page(page, wrapper);
    }

    @Override
    public List<QualityTest> getAllTestsByProduct(Long productId) {
        return this.list(new LambdaQueryWrapper<QualityTest>()
                .eq(QualityTest::getProductId, productId)
                .orderByDesc(QualityTest::getTestedAt));
    }
}
