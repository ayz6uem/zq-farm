package com.zqfarm.service;

import com.zqfarm.entity.TraceCode;

import java.util.List;

public interface TraceCodeService {

    TraceCode generateTraceCode(Long productId, String batchNo);

    List<TraceCode> generateBatchTraceCodes(Long productId, String batchNo, int count);

    TraceCode getTraceCodeByCode(String code);

    List<TraceCode> getTraceCodesByProduct(Long productId);

    byte[] getQRCodeImage(String code);

    String getQRCodeBase64(String code);

    void markAsUsed(String code);
}
