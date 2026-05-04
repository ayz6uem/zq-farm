package com.zqfarm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqfarm.entity.QualityTest;
import com.zqfarm.entity.dto.QualityTestDTO;

import java.util.List;

public interface QualityTestService {

    QualityTest createTest(Long productId, QualityTestDTO dto);

    QualityTest updateTest(Long testId, QualityTestDTO dto);

    void deleteTest(Long testId);

    QualityTest getTestById(Long testId);

    Page<QualityTest> getTestsByProduct(Long productId, int pageNum, int pageSize);

    List<QualityTest> getAllTestsByProduct(Long productId);
}
