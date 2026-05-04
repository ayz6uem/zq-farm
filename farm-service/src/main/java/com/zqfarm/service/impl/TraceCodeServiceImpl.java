package com.zqfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zqfarm.common.exception.BusinessException;
import com.zqfarm.common.util.QRCodeUtil;
import com.zqfarm.dao.mapper.ProductMapper;
import com.zqfarm.dao.mapper.TraceCodeMapper;
import com.zqfarm.entity.Product;
import com.zqfarm.entity.TraceCode;
import com.zqfarm.service.TraceCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraceCodeServiceImpl extends ServiceImpl<TraceCodeMapper, TraceCode> implements TraceCodeService {

    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${farm.trace.base-url:https://farm.zq.com}")
    private String baseUrl;

    private static final String TRACE_CODE_SET_KEY = "farm:trace:code:set:";
    private static final int MAX_BATCH_COUNT = 1000;
    private static final int MAX_RETRY = 5;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TraceCode generateTraceCode(Long productId, String batchNo) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw BusinessException.of(404, "产品不存在");
        }

        String code = generateUniqueCode();
        String qrContent = QRCodeUtil.generateTraceQRCodeContent(code, baseUrl);
        String qrCodeBase64 = QRCodeUtil.generateQRCodeBase64(qrContent);

        TraceCode traceCode = new TraceCode();
        traceCode.setProductId(productId);
        traceCode.setCode(code);
        traceCode.setQrCodeUrl(qrCodeBase64);
        traceCode.setBatchNo(batchNo);
        traceCode.setUsed(false);
        traceCode.setCreatedAt(LocalDateTime.now());

        this.save(traceCode);
        log.info("生成溯源码成功: productId={}, code={}", productId, code);
        return traceCode;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<TraceCode> generateBatchTraceCodes(Long productId, String batchNo, int count) {
        if (count > MAX_BATCH_COUNT) {
            throw BusinessException.of("批量生成数量不能超过 " + MAX_BATCH_COUNT);
        }

        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw BusinessException.of(404, "产品不存在");
        }

        List<TraceCode> traceCodes = new ArrayList<>(count);
        List<String> generatedCodes = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String code = generateUniqueCode();
            String qrContent = QRCodeUtil.generateTraceQRCodeContent(code, baseUrl);
            String qrCodeBase64 = QRCodeUtil.generateQRCodeBase64(qrContent);

            TraceCode traceCode = new TraceCode();
            traceCode.setProductId(productId);
            traceCode.setCode(code);
            traceCode.setQrCodeUrl(qrCodeBase64);
            traceCode.setBatchNo(batchNo);
            traceCode.setUsed(false);
            traceCode.setCreatedAt(LocalDateTime.now());

            traceCodes.add(traceCode);
            generatedCodes.add(code);
        }

        this.saveBatch(traceCodes);
        log.info("批量生成溯源码成功: productId={}, count={}", productId, count);
        return traceCodes;
    }

    @Override
    public TraceCode getTraceCodeByCode(String code) {
        return baseMapper.findByCode(code)
                .orElseThrow(() -> BusinessException.of(404, "溯源码不存在"));
    }

    @Override
    public List<TraceCode> getTraceCodesByProduct(Long productId) {
        return this.list(new LambdaQueryWrapper<TraceCode>()
                .eq(TraceCode::getProductId, productId)
                .orderByDesc(TraceCode::getCreatedAt));
    }

    @Override
    public byte[] getQRCodeImage(String code) {
        TraceCode traceCode = getTraceCodeByCode(code);
        String qrContent = QRCodeUtil.generateTraceQRCodeContent(code, baseUrl);
        return QRCodeUtil.generateQRCodeImage(qrContent);
    }

    @Override
    public String getQRCodeBase64(String code) {
        TraceCode traceCode = getTraceCodeByCode(code);
        String qrContent = QRCodeUtil.generateTraceQRCodeContent(code, baseUrl);
        return QRCodeUtil.generateQRCodeBase64(qrContent);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsUsed(String code) {
        TraceCode traceCode = getTraceCodeByCode(code);
        if (Boolean.TRUE.equals(traceCode.getUsed())) {
            throw BusinessException.of("该溯源码已被使用");
        }

        traceCode.setUsed(true);
        this.updateById(traceCode);
        log.info("溯源码标记为已使用: code={}", code);
    }

    private String generateUniqueCode() {
        for (int i = 0; i < MAX_RETRY; i++) {
            String code = generateCode();
            String redisKey = TRACE_CODE_SET_KEY + code;

            Boolean success = redisTemplate.opsForValue()
                    .setIfAbsent(redisKey, 1, 365, TimeUnit.DAYS);

            if (Boolean.TRUE.equals(success)) {
                int dbCount = baseMapper.countByCode(code);
                if (dbCount == 0) {
                    log.info("生成唯一溯源码: code={}", code);
                    return code;
                } else {
                    redisTemplate.delete(redisKey);
                }
            }
        }
        throw BusinessException.of("生成溯源码失败，请稍后重试");
    }

    private String generateCode() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
        String random = java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "TRACE" + timestamp + random;
    }
}
