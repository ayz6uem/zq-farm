package com.zqfarm.common.constant;

public class CommonConstants {

    private CommonConstants() {
    }

    public static final String DEFAULT_PAGE_SIZE = "10";
    public static final String DEFAULT_PAGE_NUM = "1";

    public static final String TRACE_CODE_PREFIX = "TRACE";

    public static final String ORDER_PREFIX = "ORD";
    public static final int ORDER_NO_LENGTH = 20;

    public static final String QR_CODE_BASE_URL = "https://farm.zq.com";

    public static final int MAX_BATCH_TRACE_CODE = 1000;

    public static final int PRODUCT_CACHE_EXPIRE_SECONDS = 300;

    public static final String CACHE_KEY_PRODUCT = "farm:product:";
    public static final String CACHE_KEY_FARM = "farm:farm:";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_FARM_OWNER = "FARM_OWNER";
    public static final String ROLE_CUSTOMER = "CUSTOMER";

    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";

    public static final String REDIS_KEY_TRACE_CODE = "farm:trace:code:";
    public static final String REDIS_KEY_TRACE_QUERY = "farm:trace:query:";
    public static final String REDIS_KEY_STOCK_LOCK = "farm:stock:lock:";
}
