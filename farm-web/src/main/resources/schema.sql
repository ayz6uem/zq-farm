-- 农产品产地溯源与订单采集系统数据库初始化脚本
-- MySQL 8.x 版本

-- 创建数据库
CREATE DATABASE IF NOT EXISTS zq_farm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE zq_farm;

-- 农场表
CREATE TABLE IF NOT EXISTS farm (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(200) NOT NULL COMMENT '农场名称',
    owner_id BIGINT NOT NULL COMMENT '农场主用户ID',
    address VARCHAR(500) COMMENT '详细地址',
    province VARCHAR(50) COMMENT '省份',
    city VARCHAR(50) COMMENT '城市',
    area DECIMAL(10,2) COMMENT '面积(亩)',
    farm_type VARCHAR(50) NOT NULL COMMENT '农场类型: CROP/FRUIT/VEGETABLE/LIVESTOCK/AQUACULTURE/TEA',
    certification VARCHAR(50) DEFAULT 'NONE' COMMENT '认证类型: ORGANIC/GREEN/GEA_FREE/NONE',
    certification_no VARCHAR(100) COMMENT '认证编号',
    certification_expiry DATE COMMENT '认证有效期',
    description TEXT COMMENT '农场描述',
    images JSON COMMENT '农场图片列表(JSON数组)',
    latitude DECIMAL(10,7) COMMENT '纬度',
    longitude DECIMAL(10,7) COMMENT '经度',
    status VARCHAR(50) DEFAULT 'PENDING' COMMENT '状态: PENDING/APPROVED/SUSPENDED',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_owner_id (owner_id),
    INDEX idx_status (status),
    INDEX idx_province_city (province, city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农场表';

-- 产品表
CREATE TABLE IF NOT EXISTS product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    farm_id BIGINT NOT NULL COMMENT '所属农场ID',
    name VARCHAR(200) NOT NULL COMMENT '产品名称',
    category VARCHAR(50) NOT NULL COMMENT '产品分类: GRAIN/FRUIT/VEGETABLE/MEAT/SEAFOOD/DAIRY/TEA/HONEY/OTHER',
    variety VARCHAR(100) COMMENT '品种',
    description TEXT COMMENT '产品描述',
    images JSON COMMENT '产品图片列表(JSON数组)',
    unit VARCHAR(50) NOT NULL COMMENT '单位: KG/JIN/BOX/PIECE',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    min_order_qty INT DEFAULT 1 COMMENT '最小起订量',
    stock INT DEFAULT 0 COMMENT '库存数量',
    shelf_life_days INT COMMENT '保质期(天)',
    storage_method VARCHAR(200) COMMENT '储存方式',
    origin VARCHAR(200) COMMENT '产地详情',
    planting_date DATE COMMENT '种植/养殖日期',
    harvest_date DATE COMMENT '收获日期',
    status VARCHAR(50) DEFAULT 'PRE_SALE' COMMENT '状态: PRE_SALE/ON_SALE/SOLD_OUT/OFF_SHELF',
    sales_count INT DEFAULT 0 COMMENT '已售数量',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_farm_id (farm_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    FOREIGN KEY (farm_id) REFERENCES farm(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品表';

-- 生产记录表
CREATE TABLE IF NOT EXISTS production_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    stage VARCHAR(50) NOT NULL COMMENT '阶段: PLANTING/GROWING/FERTILIZING/PEST_CONTROL/HARVESTING/PACKAGING',
    description TEXT COMMENT '描述',
    images JSON COMMENT '过程照片(JSON数组)',
    record_date DATE NOT NULL COMMENT '记录日期',
    operator_name VARCHAR(100) COMMENT '操作人姓名',
    inputs JSON COMMENT '使用的投入品(JSON数组)',
    weather VARCHAR(100) COMMENT '天气情况',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_product_id (product_id),
    INDEX idx_record_date (record_date),
    FOREIGN KEY (product_id) REFERENCES product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产记录表';

-- 质检报告表
CREATE TABLE IF NOT EXISTS quality_test (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    test_type VARCHAR(50) NOT NULL COMMENT '检测类型: PESTICIDE_RESIDUE/HEAVY_METAL/MICROBE/NUTRITION',
    test_items JSON NOT NULL COMMENT '检测项目及结果(JSON)',
    overall_result VARCHAR(50) NOT NULL COMMENT '整体结果: PASSED/FAILED',
    report_url VARCHAR(500) COMMENT '报告URL',
    tested_by VARCHAR(100) COMMENT '检测人/机构',
    tested_at DATETIME NOT NULL COMMENT '检测时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_product_id (product_id),
    INDEX idx_test_date (tested_at),
    FOREIGN KEY (product_id) REFERENCES product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检报告表';

-- 溯源码表
CREATE TABLE IF NOT EXISTS trace_code (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    product_id BIGINT NOT NULL COMMENT '产品ID',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '唯一溯源码',
    qr_code_url VARCHAR(500) COMMENT '二维码URL',
    batch_no VARCHAR(100) COMMENT '批次号',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_product_id (product_id),
    INDEX idx_code (code),
    INDEX idx_batch_no (batch_no),
    FOREIGN KEY (product_id) REFERENCES product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源码表';

-- 订单表
CREATE TABLE IF NOT EXISTS customer_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    customer_name VARCHAR(100) NOT NULL COMMENT '客户姓名',
    customer_phone VARCHAR(20) NOT NULL COMMENT '客户电话',
    shipping_address JSON NOT NULL COMMENT '收货地址(JSON)',
    items JSON NOT NULL COMMENT '商品明细(JSON数组)',
    total_amount DECIMAL(12,2) NOT NULL COMMENT '订单总金额',
    shipping_fee DECIMAL(10,2) DEFAULT 0 COMMENT '运费',
    status VARCHAR(50) DEFAULT 'PENDING' COMMENT '状态: PENDING/CONFIRMED/PACKING/SHIPPED/DELIVERED/CANCELLED/REFUNDED',
    tracking_no VARCHAR(100) COMMENT '物流单号',
    logistics_company VARCHAR(100) COMMENT '物流公司',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    shipped_at DATETIME COMMENT '发货时间',
    delivered_at DATETIME COMMENT '收货时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_no (order_no),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单评价表
CREATE TABLE IF NOT EXISTS order_review (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    rating INT NOT NULL COMMENT '评分(1-5)',
    content TEXT COMMENT '评价内容',
    images JSON COMMENT '评价图片(JSON数组)',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_id (order_id),
    INDEX idx_customer_id (customer_id),
    FOREIGN KEY (order_id) REFERENCES customer_order(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';

-- 农场景图表
CREATE TABLE IF NOT EXISTS farm_gallery (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    farm_id BIGINT NOT NULL COMMENT '农场ID',
    image_url VARCHAR(500) NOT NULL COMMENT '图片URL',
    caption VARCHAR(200) COMMENT '图片说明',
    category VARCHAR(50) NOT NULL COMMENT '分类: FIELD/EQUIPMENT/HARVEST/TEAM',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    uploaded_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_farm_id (farm_id),
    INDEX idx_category (category),
    FOREIGN KEY (farm_id) REFERENCES farm(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农场景图表';

-- 溯源查询记录表 (用于统计溯源查询量)
CREATE TABLE IF NOT EXISTS trace_query_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    trace_code VARCHAR(50) NOT NULL COMMENT '溯源码',
    product_id BIGINT COMMENT '产品ID',
    ip VARCHAR(50) COMMENT '查询IP',
    user_agent VARCHAR(500) COMMENT 'User-Agent',
    queried_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '查询时间',
    INDEX idx_trace_code (trace_code),
    INDEX idx_queried_at (queried_at),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='溯源查询记录表';
