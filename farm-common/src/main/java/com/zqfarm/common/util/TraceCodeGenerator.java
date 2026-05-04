package com.zqfarm.common.util;

import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class TraceCodeGenerator {

    private static final String TRACE_CODE_PREFIX = "TRACE";
    private static final String TRACE_CODE_SET_KEY = "farm:trace:code:set";
    private static final String TRACE_CODE_COUNTER_KEY = "farm:trace:code:counter";
    private static final int CODE_LENGTH = 12;
    private static final int MAX_RETRY = 10;

    private final RedisTemplate<String, Object> redisTemplate;

    public TraceCodeGenerator(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public String generateCode() {
        for (int i = 0; i < MAX_RETRY; i++) {
            String code = generateUniqueCode();
            Boolean success = redisTemplate.opsForValue()
                    .setIfAbsent(TRACE_CODE_SET_KEY + ":" + code, 1, 365, TimeUnit.DAYS);

            if (Boolean.TRUE.equals(success)) {
                log.info("生成溯源码成功: {}", code);
                return code;
            }
        }
        log.error("生成溯源码失败，重试次数已达上限");
        throw new RuntimeException("生成溯源码失败，请稍后重试");
    }

    public List<String> generateBatchCodes(int count) {
        List<String> codes = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            codes.add(generateCode());
        }
        return codes;
    }

    private String generateUniqueCode() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = IdUtil.simpleUUID().substring(0, 6).toUpperCase();
        return TRACE_CODE_PREFIX + timestamp.substring(8) + random;
    }

    public boolean isCodeExists(String code) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(TRACE_CODE_SET_KEY + ":" + code));
    }

    public void recordTraceQuery(String code, String ip) {
        String key = "farm:trace:query:" + code + ":" + ip + ":" + System.currentTimeMillis();
        redisTemplate.opsForValue().set(key, 1, 7, TimeUnit.DAYS);

        String dailyKey = "farm:trace:query:daily:" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        redisTemplate.opsForValue().increment(dailyKey);
    }
}
