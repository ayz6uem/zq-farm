package com.zqfarm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zqfarm.entity.ProductionRecord;
import com.zqfarm.entity.dto.ProductionRecordDTO;

import java.util.List;

public interface ProductionRecordService {

    ProductionRecord createRecord(Long productId, ProductionRecordDTO dto);

    ProductionRecord updateRecord(Long recordId, ProductionRecordDTO dto);

    void deleteRecord(Long recordId);

    ProductionRecord getRecordById(Long recordId);

    Page<ProductionRecord> getRecordsByProduct(Long productId, int pageNum, int pageSize);

    List<ProductionRecord> getAllRecordsByProduct(Long productId);
}
