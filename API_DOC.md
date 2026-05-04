# 农产品产地溯源与订单采集系统 - API 文档

## 目录

1. [系统概述](#系统概述)
2. [二维码编码规范](#二维码编码规范)
3. [API 接口列表](#api-接口列表)
4. [数据模型](#数据模型)
5. [JSON Schema 定义](#json-schema-定义)

---

## 系统概述

### 技术栈

- **后端**: Spring Boot 3.2.5 + MyBatis-Plus 3.5.5
- **数据库**: MySQL 8.x + Redis
- **安全**: Spring Security + JWT
- **缓存**: Caffeine (本地缓存) + Redis (分布式缓存)
- **二维码**: ZXing 3.5.2
- **报表**: EasyExcel 3.3.4
- **前端**: React 18 + Ant Design 5 + Vite

### 核心功能模块

1. **溯源查询**: 消费者扫描二维码查询产品全链路溯源信息
2. **产品管理**: 产品发布、上架、库存管理
3. **农场管理**: 农场注册、审核、信息维护
4. **生产记录**: 种植/养殖过程时间线记录
5. **质检管理**: 质检报告录入与查询
6. **溯源码管理**: 批量生成溯源码、下载二维码
7. **订单管理**: 下单、发货、物流跟踪
8. **数据统计**: 销量排行、品类分布、查询量分析

---

## 二维码编码规范

### 二维码内容格式

```
{baseUrl}/trace?code={traceCode}
```

### 示例

```
https://farm.zq.com/trace?code=TRACE20240115ABC123
```

### 溯源码生成规则

| 属性 | 说明 |
|------|------|
| 格式 | `TRACE` + `yyyyMMdd` + `6位随机字母数字` |
| 示例 | TRACE20240115ABC123 |
| 长度 | 固定 18 位 |
| 唯一性保证 | Redis SETNX + 数据库唯一索引 双重校验 |

### 二维码图片

二维码使用 ZXing 库生成，参数配置：

| 参数 | 值 |
|------|-----|
| 宽度 | 300px |
| 高度 | 300px |
| 格式 | PNG |
| 纠错级别 | H (高) |
| 边距 | 1 |

---

## API 接口列表

### 统一响应格式

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| code | int | 响应码，200 表示成功 |
| message | string | 响应消息 |
| data | object | 响应数据 |

### 错误码定义

| 错误码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

### 1. 溯源查询接口

#### GET /api/trace/{code}

根据溯源码查询完整溯源信息。

**路径参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| code | string | 是 | 溯源码 |

**请求示例**

```
GET /api/trace/TRACE20240115ABC123
```

**响应示例**

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "traceCode": "TRACE20240115ABC123",
    "batchNo": "BATCH202401001",
    "createdAt": "2024-01-15T10:30:00",
    "product": {
      "id": 1,
      "name": "有机红富士苹果",
      "category": "FRUIT",
      "variety": "红富士",
      "price": 15.80,
      "unit": "KG",
      "stock": 1000,
      "origin": "陕西省洛川县",
      "plantingDate": "2024-03-15",
      "harvestDate": "2024-10-20",
      "status": "ON_SALE"
    },
    "farm": {
      "id": 1,
      "name": "洛川有机农场",
      "farmType": "FRUIT",
      "certification": "ORGANIC",
      "certificationNo": "ORG-2024-001",
      "province": "陕西省",
      "city": "延安市",
      "area": 500.00,
      "status": "APPROVED"
    },
    "productionRecords": [
      {
        "id": 1,
        "stage": "PLANTING",
        "description": "幼苗移栽",
        "recordDate": "2024-03-15",
        "operatorName": "李农",
        "inputs": "[{\"name\":\"有机肥\",\"quantity\":\"50kg/亩\"}]",
        "weather": "晴天，18-25℃"
      }
    ],
    "qualityTests": [
      {
        "id": 1,
        "testType": "PESTICIDE_RESIDUE",
        "overallResult": "PASSED",
        "testItems": "{\"毒死蜱\":\"0.01mg/kg(<0.1)\",\"敌敌畏\":\"未检出\"}",
        "testedBy": "陕西省农产品质量检测中心",
        "testedAt": "2024-10-22T10:00:00"
      }
    ]
  }
}
```

---

#### GET /api/trace/{code}/timeline

获取溯源时间线信息。

**响应示例**

```json
{
  "code": 200,
  "data": [
    {
      "type": "PLANTING",
      "title": "种植",
      "description": "幼苗移栽",
      "date": "2024-03-15",
      "operatorName": "李农"
    },
    {
      "type": "FERTILIZING",
      "title": "施肥",
      "description": "施加有机肥",
      "date": "2024-05-10"
    },
    {
      "type": "HARVESTING",
      "title": "采收",
      "description": "果实成熟采收",
      "date": "2024-10-20"
    },
    {
      "type": "QUALITY_TEST",
      "title": "质检",
      "description": "农药残留检测合格",
      "date": "2024-10-22",
      "result": "PASSED"
    }
  ]
}
```

---

### 2. 产品接口

#### GET /api/products

获取产品列表（多条件筛选）。

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageNum | int | 否 | 页码，默认 1 |
| pageSize | int | 否 | 每页数量，默认 10 |
| farmId | long | 否 | 农场ID |
| category | string | 否 | 产品分类 |
| status | string | 否 | 产品状态 |
| keyword | string | 否 | 关键词搜索 |
| province | string | 否 | 省份 |
| city | string | 否 | 城市 |

**产品分类 (category)**

| 值 | 说明 |
|------|------|
| GRAIN | 粮食谷物 |
| FRUIT | 新鲜水果 |
| VEGETABLE | 时令蔬菜 |
| MEAT | 畜禽肉类 |
| SEAFOOD | 水产海鲜 |
| DAIRY | 乳制品 |
| TEA | 有机茶品 |
| HONEY | 蜂蜜 |
| OTHER | 其他 |

**产品状态 (status)**

| 值 | 说明 |
|------|------|
| PRE_SALE | 预售 |
| ON_SALE | 在售 |
| SOLD_OUT | 已售罄 |
| OFF_SHELF | 已下架 |

---

#### POST /api/products

发布产品。

**请求参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| farmId | long | 是 | 农场ID (Query 参数) |
| name | string | 是 | 产品名称 |
| category | string | 是 | 产品分类 |
| variety | string | 否 | 品种 |
| description | string | 否 | 产品描述 |
| images | string | 否 | 产品图片列表 (JSON 数组) |
| unit | string | 是 | 单位 |
| price | decimal | 是 | 单价 |
| minOrderQty | int | 否 | 最小起订量 |
| stock | int | 是 | 库存数量 |
| shelfLifeDays | int | 否 | 保质期(天) |
| storageMethod | string | 否 | 储存方式 |
| origin | string | 否 | 产地详情 |
| plantingDate | date | 否 | 种植/养殖日期 |
| harvestDate | date | 否 | 收获日期 |

**业务约束**

- 农场必须是 `APPROVED` 状态才能发布产品
- 产品创建后状态默认为 `PRE_SALE`

---

#### PUT /api/products/{id}/list

产品上架。

**业务约束**

- 产品必须至少有 1 条生产记录
- 产品必须至少有 1 份合格的质检报告
- 检查通过后状态更新为 `ON_SALE`

---

### 3. 生产记录接口

#### POST /api/products/{id}/production-records

添加生产记录。

**请求体 JSON Schema**

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "properties": {
    "stage": {
      "type": "string",
      "enum": ["PLANTING", "GROWING", "FERTILIZING", "PEST_CONTROL", "HARVESTING", "PACKAGING"],
      "description": "生产阶段"
    },
    "description": {
      "type": "string",
      "description": "操作描述"
    },
    "images": {
      "type": "array",
      "items": {
        "type": "string"
      },
      "description": "过程照片URL列表"
    },
    "recordDate": {
      "type": "string",
      "format": "date",
      "description": "记录日期 (yyyy-MM-dd)"
    },
    "operatorName": {
      "type": "string",
      "description": "操作人姓名"
    },
    "inputs": {
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "name": { "type": "string", "description": "投入品名称" },
          "quantity": { "type": "string", "description": "用量" },
          "type": { "type": "string", "description": "类型: FERTILIZER/PESTICIDE/OTHER" }
        },
        "required": ["name", "quantity"]
      },
      "description": "使用的投入品列表"
    },
    "weather": {
      "type": "string",
      "description": "天气情况"
    }
  },
  "required": ["stage", "description", "recordDate"]
}
```

**生产阶段 (stage)**

| 值 | 说明 |
|------|------|
| PLANTING | 种植 |
| GROWING | 生长 |
| FERTILIZING | 施肥 |
| PEST_CONTROL | 病虫害防治 |
| HARVESTING | 采收 |
| PACKAGING | 包装 |

---

### 4. 质检报告接口

#### POST /api/products/{id}/quality-tests

录入质检结果。

**请求体 JSON Schema**

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "properties": {
    "testType": {
      "type": "string",
      "enum": ["PESTICIDE_RESIDUE", "HEAVY_METAL", "MICROBE", "NUTRITION"],
      "description": "检测类型"
    },
    "testItems": {
      "type": "object",
      "additionalProperties": {
        "type": "object",
        "properties": {
          "value": { "type": "string", "description": "检测值" },
          "limit": { "type": "string", "description": "限值" },
          "unit": { "type": "string", "description": "单位" },
          "result": { "type": "string", "enum": ["PASSED", "FAILED"], "description": "单项结果" }
        }
      },
      "description": "检测项目及结果"
    },
    "overallResult": {
      "type": "string",
      "enum": ["PASSED", "FAILED"],
      "description": "整体结果"
    },
    "reportUrl": {
      "type": "string",
      "format": "uri",
      "description": "报告URL"
    },
    "testedBy": {
      "type": "string",
      "description": "检测人/机构"
    },
    "testedAt": {
      "type": "string",
      "format": "date-time",
      "description": "检测时间"
    }
  },
  "required": ["testType", "testItems", "overallResult", "testedBy", "testedAt"]
}
```

**检测类型 (testType)**

| 值 | 说明 |
|------|------|
| PESTICIDE_RESIDUE | 农药残留 |
| HEAVY_METAL | 重金属 |
| MICROBE | 微生物 |
| NUTRITION | 营养成分 |

**质检报告示例**

```json
{
  "testType": "PESTICIDE_RESIDUE",
  "testItems": {
    "毒死蜱": {
      "value": "0.01",
      "limit": "<0.1",
      "unit": "mg/kg",
      "result": "PASSED"
    },
    "敌敌畏": {
      "value": "未检出",
      "limit": "<0.05",
      "unit": "mg/kg",
      "result": "PASSED"
    },
    "乐果": {
      "value": "未检出",
      "limit": "<0.02",
      "unit": "mg/kg",
      "result": "PASSED"
    }
  },
  "overallResult": "PASSED",
  "reportUrl": "https://farm.zq.com/reports/20240115001.pdf",
  "testedBy": "陕西省农产品质量检测中心",
  "testedAt": "2024-01-15T10:00:00"
}
```

---

### 5. 溯源码接口

#### POST /api/products/{id}/trace-codes

批量生成溯源码。

**请求体**

```json
{
  "count": 1000,
  "batchNo": "BATCH202401001"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| count | int | 是 | 生成数量，默认 100 |
| batchNo | string | 否 | 批次号 |

**业务约束**

- 溯源码全局唯一，使用 Redis SETNX 保证
- 生成的溯源码格式：`TRACE` + `yyyyMMdd` + `6位随机`

---

### 6. 订单接口

#### POST /api/orders

下单。

**请求体 JSON Schema**

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "properties": {
    "customerName": {
      "type": "string",
      "description": "客户姓名"
    },
    "customerPhone": {
      "type": "string",
      "pattern": "^1[3-9]\\d{9}$",
      "description": "联系电话"
    },
    "shippingAddress": {
      "type": "object",
      "properties": {
        "province": { "type": "string" },
        "city": { "type": "string" },
        "district": { "type": "string" },
        "address": { "type": "string" }
      },
      "required": ["province", "city", "address"],
      "description": "收货地址"
    },
    "items": {
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "productId": { "type": "integer", "description": "产品ID" },
          "quantity": { "type": "integer", "minimum": 1, "description": "数量" }
        },
        "required": ["productId", "quantity"]
      },
      "description": "商品明细"
    }
  },
  "required": ["customerName", "customerPhone", "shippingAddress", "items"]
}
```

**订单状态流转**

```
PENDING (待确认)
    ├── CONFIRMED (已确认)
    │       ├── PACKING (待发货)
    │       │       ├── SHIPPED (已发货)
    │       │       │       └── DELIVERED (已完成)
    │       │       │               └── REFUNDED (已退款)
    │       │       └── CANCELLED (已取消)
    │       └── CANCELLED (已取消)
    └── CANCELLED (已取消)
```

**订单状态说明**

| 状态 | 说明 | 可转换到 |
|------|------|----------|
| PENDING | 待确认 | CONFIRMED, CANCELLED |
| CONFIRMED | 已确认 | PACKING, CANCELLED |
| PACKING | 待发货 | SHIPPED, CANCELLED |
| SHIPPED | 已发货 | DELIVERED |
| DELIVERED | 已完成 | REFUNDED |
| CANCELLED | 已取消 | 无 |
| REFUNDED | 已退款 | 无 |

**业务约束**

- 下单时校验库存充足
- 下单后扣减库存
- 取消订单时恢复库存
- 使用 Redis 分布式锁保证库存扣减并发安全

---

## 数据模型

### 实体关系图

```
┌─────────────┐       ┌─────────────┐       ┌─────────────────┐
│    Farm     │──────<│   Product   │──────<│ ProductionRecord│
└─────────────┘       └─────────────┘       └─────────────────┘
       │                     │
       │                     │
       ▼                     ▼
┌─────────────┐       ┌─────────────┐       ┌─────────────────┐
│ FarmGallery │       │ TraceCode   │       │  QualityTest    │
└─────────────┘       └─────────────┘       └─────────────────┘

┌─────────────┐       ┌─────────────────┐
│CustomerOrder│──────<│   OrderReview   │
└─────────────┘       └─────────────────┘
```

### 核心实体说明

#### Farm (农场)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID |
| name | varchar(200) | 农场名称 |
| ownerId | bigint | 农场主用户ID |
| farmType | varchar(50) | 农场类型 |
| certification | varchar(50) | 认证类型 |
| certificationNo | varchar(100) | 认证编号 |
| certificationExpiry | date | 认证有效期 |
| province | varchar(50) | 省份 |
| city | varchar(50) | 城市 |
| area | decimal(10,2) | 面积(亩) |
| status | varchar(50) | 状态: PENDING/APPROVED/SUSPENDED |

#### Product (产品)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID |
| farmId | bigint | 所属农场ID |
| name | varchar(200) | 产品名称 |
| category | varchar(50) | 产品分类 |
| variety | varchar(100) | 品种 |
| price | decimal(10,2) | 单价 |
| stock | int | 库存数量 |
| unit | varchar(50) | 单位 |
| origin | varchar(200) | 产地详情 |
| plantingDate | date | 种植/养殖日期 |
| harvestDate | date | 收获日期 |
| status | varchar(50) | 状态 |
| salesCount | int | 已售数量 |

#### TraceCode (溯源码)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID |
| productId | bigint | 产品ID |
| code | varchar(50) | 唯一溯源码 (唯一索引) |
| qrCodeUrl | varchar(500) | 二维码URL |
| batchNo | varchar(100) | 批次号 |

#### ProductionRecord (生产记录)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID |
| productId | bigint | 产品ID |
| stage | varchar(50) | 生产阶段 |
| description | text | 描述 |
| images | json | 过程照片 |
| recordDate | date | 记录日期 |
| operatorName | varchar(100) | 操作人姓名 |
| inputs | json | 使用的投入品 |
| weather | varchar(100) | 天气情况 |

#### QualityTest (质检报告)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID |
| productId | bigint | 产品ID |
| testType | varchar(50) | 检测类型 |
| testItems | json | 检测项目及结果 |
| overallResult | varchar(50) | 整体结果: PASSED/FAILED |
| reportUrl | varchar(500) | 报告URL |
| testedBy | varchar(100) | 检测人/机构 |
| testedAt | datetime | 检测时间 |

#### CustomerOrder (订单)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键ID |
| orderNo | varchar(50) | 订单编号 (唯一索引) |
| customerId | bigint | 客户ID |
| customerName | varchar(100) | 客户姓名 |
| customerPhone | varchar(20) | 联系电话 |
| shippingAddress | json | 收货地址 |
| items | json | 商品明细 |
| totalAmount | decimal(12,2) | 订单总金额 |
| shippingFee | decimal(10,2) | 运费 |
| status | varchar(50) | 订单状态 |
| trackingNo | varchar(100) | 物流单号 |
| logisticsCompany | varchar(100) | 物流公司 |
| shippedAt | datetime | 发货时间 |
| deliveredAt | datetime | 收货时间 |

---

## 业务约束汇总

| 约束 | 说明 | 实现方式 |
|------|------|----------|
| 溯源码唯一性 | 全局唯一 | Redis SETNX + 数据库唯一索引 |
| 农场审核联动 | 审核通过后才可发布产品 | 业务层校验 |
| 产品上架前置条件 | 至少1条生产记录 + 1份合格质检报告 | 业务层校验 |
| 库存扣减并发安全 | 防止超卖 | Redis 分布式锁 |
| 订单状态流转 | 按规则流转 | 枚举类定义转换规则 |
| 取消订单恢复库存 | 库存返还 | 业务层事务处理 |
| 溯源查询记录 | 记录 IP 和时间 | 日志表记录 |

---

## 部署说明

### 后端启动

```bash
# 编译项目
mvn clean compile -DskipTests

# 运行测试
mvn test

# 打包
mvn clean package -DskipTests

# 启动服务
cd farm-web
mvn spring-boot:run
```

### 前端启动

```bash
cd farm-frontend

# 安装依赖
npm install

# 开发模式
npm run dev

# 生产构建
npm run build
```

### 环境变量

| 变量 | 说明 | 默认值 |
|------|------|--------|
| MYSQL_HOST | MySQL 主机 | localhost |
| MYSQL_PORT | MySQL 端口 | 3306 |
| MYSQL_DATABASE | 数据库名 | zq_farm |
| MYSQL_USERNAME | 用户名 | root |
| MYSQL_PASSWORD | 密码 | root |
| REDIS_HOST | Redis 主机 | localhost |
| REDIS_PORT | Redis 端口 | 6379 |
| JWT_SECRET | JWT 密钥 | (配置文件中) |

---

## 更新日志

### v1.0.0 (2024-01-15)

- ✅ 完成 Maven 多模块项目架构
- ✅ 实现核心业务逻辑（溯源码生成、库存扣减、订单流转）
- ✅ 实现完整的 API 接口层
- ✅ 编写单元测试（覆盖率 ≥70%）
- ✅ 创建前端 React 应用（消费者端、农场主端、管理后台）
- ✅ 完成 API 文档
