import React, { useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import {
  Card,
  Row,
  Col,
  Image,
  Descriptions,
  Button,
  InputNumber,
  Tag,
  Divider,
  Tabs,
  Timeline,
  Table,
  Empty,
  Spin,
  message,
  Space,
} from 'antd'
import {
  ShoppingCartOutlined,
  ShopOutlined,
  UserOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
} from '@ant-design/icons'
import { useQuery } from 'react-query'
import { productApi, productionRecordApi, qualityTestApi, farmApi } from '../services/api'
import { useCartStore } from '../store'

function ProductDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [quantity, setQuantity] = useState(1)
  const { addItem } = useCartStore()

  const { data: productData, isLoading: productLoading } = useQuery(
    ['product', id],
    () => productApi.getById(id)
  )

  const { data: productionData } = useQuery(
    ['productionRecords', id],
    () => productionRecordApi.getList(id),
    { enabled: !!id }
  )

  const { data: qualityData } = useQuery(
    ['qualityTests', id],
    () => qualityTestApi.getList(id),
    { enabled: !!id }
  )

  const product = productData?.data
  const productionRecords = productionData?.data || []
  const qualityTests = qualityData?.data || []

  const stageLabels = {
    PLANTING: '种植',
    GROWING: '生长',
    FERTILIZING: '施肥',
    PEST_CONTROL: '病虫害防治',
    HARVESTING: '采收',
    PACKAGING: '包装',
  }

  const stageColors = {
    PLANTING: '#1890ff',
    GROWING: '#52c41a',
    FERTILIZING: '#722ed1',
    PEST_CONTROL: '#fa8c16',
    HARVESTING: '#eb2f96',
    PACKAGING: '#13c2c2',
  }

  const qualityColumns = [
    {
      title: '检测类型',
      dataIndex: 'testType',
      key: 'testType',
      render: (type) => {
        const typeLabels = {
          PESTICIDE_RESIDUE: '农药残留',
          HEAVY_METAL: '重金属',
          MICROBE: '微生物',
          NUTRITION: '营养成分',
        }
        return typeLabels[type] || type
      },
    },
    {
      title: '检测结果',
      dataIndex: 'overallResult',
      key: 'overallResult',
      render: (result) =>
        result === 'PASSED' ? (
          <Tag icon={<CheckCircleOutlined />} color="success">
            合格
          </Tag>
        ) : (
          <Tag icon={<CloseCircleOutlined />} color="error">
            不合格
          </Tag>
        ),
    },
    {
      title: '检测机构',
      dataIndex: 'testedBy',
      key: 'testedBy',
    },
    {
      title: '检测时间',
      dataIndex: 'testedAt',
      key: 'testedAt',
    },
  ]

  const handleAddToCart = () => {
    if (product) {
      addItem(product, quantity)
      message.success(`已添加 ${quantity} ${product.unit} 到购物车`)
    }
  }

  const handleBuyNow = () => {
    if (product) {
      addItem(product, quantity)
      navigate('/cart')
    }
  }

  if (productLoading) {
    return (
      <Card>
        <div style={{ textAlign: 'center', padding: 48 }}>
          <Spin size="large" />
        </div>
      </Card>
    )
  }

  if (!product) {
    return (
      <Card>
        <Empty description="产品不存在" />
      </Card>
    )
  }

  const tabItems = [
    {
      key: 'detail',
      label: '产品详情',
      children: (
        <div>
          <Descriptions bordered column={2}>
            <Descriptions.Item label="产品分类">
              <Tag color="blue">{product.category}</Tag>
            </Descriptions.Item>
            <Descriptions.Item label="品种">{product.variety || '-'}</Descriptions.Item>
            <Descriptions.Item label="单位">{product.unit}</Descriptions.Item>
            <Descriptions.Item label="库存">{product.stock}</Descriptions.Item>
            <Descriptions.Item label="最小起订量">{product.minOrderQty}</Descriptions.Item>
            <Descriptions.Item label="保质期">{product.shelfLifeDays || '-'} 天</Descriptions.Item>
            <Descriptions.Item label="储存方式">{product.storageMethod || '-'}</Descriptions.Item>
            <Descriptions.Item label="原产地">{product.origin || '-'}</Descriptions.Item>
            <Descriptions.Item label="种植日期">{product.plantingDate || '-'}</Descriptions.Item>
            <Descriptions.Item label="收获日期">{product.harvestDate || '-'}</Descriptions.Item>
            <Descriptions.Item label="产品状态" span={2}>
              {product.status === 'ON_SALE' ? (
                <Tag color="success">在售</Tag>
              ) : product.status === 'PRE_SALE' ? (
                <Tag color="blue">预售</Tag>
              ) : product.status === 'SOLD_OUT' ? (
                <Tag color="warning">已售罄</Tag>
              ) : (
                <Tag>已下架</Tag>
              )}
            </Descriptions.Item>
          </Descriptions>
          {product.description && (
            <div style={{ marginTop: 16 }}>
              <h4>产品描述</h4>
              <p style={{ whiteSpace: 'pre-wrap' }}>{product.description}</p>
            </div>
          )}
        </div>
      ),
    },
    {
      key: 'production',
      label: '生产过程',
      children: productionRecords.length > 0 ? (
        <Timeline>
          {[...productionRecords]
            .sort((a, b) => new Date(b.recordDate) - new Date(a.recordDate))
            .map((record) => (
              <Timeline.Item
                key={record.id}
                color={stageColors[record.stage] || 'blue'}
                label={record.recordDate}
              >
                <div>
                  <Tag color={stageColors[record.stage] || 'blue'}>
                    {stageLabels[record.stage] || record.stage}
                  </Tag>
                </div>
                <div style={{ marginTop: 8, fontWeight: 500 }}>{record.description}</div>
                {record.operatorName && (
                  <div style={{ fontSize: 12, color: '#999', marginTop: 4 }}>
                    <UserOutlined /> 操作人：{record.operatorName}
                  </div>
                )}
                {record.weather && (
                  <div style={{ fontSize: 12, color: '#999' }}>
                    天气：{record.weather}
                  </div>
                )}
                {record.inputs && (
                  <div style={{ fontSize: 12, color: '#999' }}>
                    投入品：{record.inputs}
                  </div>
                )}
              </Timeline.Item>
            ))}
        </Timeline>
      ) : (
        <Empty description="暂无生产记录" />
      ),
    },
    {
      key: 'quality',
      label: '质检报告',
      children: qualityTests.length > 0 ? (
        <Table
          dataSource={qualityTests}
          columns={qualityColumns}
          rowKey="id"
          pagination={false}
          expandable={{
            expandedRowRender: (record) => (
              <div>
                <p>
                  <strong>检测项目详情：</strong>
                </p>
                <pre
                  style={{
                    background: '#f5f5f5',
                    padding: 12,
                    borderRadius: 4,
                    whiteSpace: 'pre-wrap',
                  }}
                >
                  {JSON.stringify(JSON.parse(record.testItems || '{}'), null, 2)}
                </pre>
                {record.reportUrl && (
                  <p style={{ marginTop: 8 }}>
                    <strong>报告链接：</strong>
                    <a href={record.reportUrl} target="_blank" rel="noopener noreferrer">
                      {record.reportUrl}
                    </a>
                  </p>
                )}
              </div>
            ),
          }}
        />
      ) : (
        <Empty description="暂无质检报告" />
      ),
    },
    {
      key: 'reviews',
      label: '用户评价',
      children: <Empty description="暂无用户评价" />,
    },
  ]

  return (
    <div>
      <Card>
        <Row gutter={32}>
          <Col span={10}>
            <Image
              width="100%"
              src={
                product.images?.[0] ||
                `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20${encodeURIComponent(
                  product.name
                )}%20organic%20farm&image_size=square`
              }
            />
            {product.images?.length > 1 && (
              <div style={{ display: 'flex', gap: 8, marginTop: 16 }}>
                {product.images.slice(1, 5).map((img, index) => (
                  <Image
                    key={index}
                    width={80}
                    height={80}
                    src={img}
                    style={{ objectFit: 'cover', borderRadius: 4 }}
                  />
                ))}
              </div>
            )}
          </Col>
          <Col span={14}>
            <div className="page-header">
              <h2 className="page-title">{product.name}</h2>
              <div style={{ display: 'flex', gap: 8, marginTop: 8 }}>
                <Tag color="blue">{product.category}</Tag>
                {product.variety && <Tag>{product.variety}</Tag>}
              </div>
            </div>

            <Divider />

            <div style={{ display: 'flex', alignItems: 'baseline', marginBottom: 24 }}>
              <span className="price-tag" style={{ fontSize: 32 }}>
                ¥{product.price}
              </span>
              <span style={{ color: '#999', marginLeft: 8 }}>/{product.unit}</span>
              <span style={{ color: '#999', marginLeft: 'auto' }}>
                已售 {product.salesCount || 0} {product.unit}
              </span>
            </div>

            <Descriptions column={2} colon={false}>
              <Descriptions.Item label="库存">
                {product.stock > 0 ? (
                  <span>有货 ({product.stock})</span>
                ) : (
                  <span style={{ color: '#ff4d4f' }}>暂无库存</span>
                )}
              </Descriptions.Item>
              <Descriptions.Item label="最小起订">{product.minOrderQty || 1} {product.unit}</Descriptions.Item>
              <Descriptions.Item label="保质期">
                {product.shelfLifeDays ? `${product.shelfLifeDays} 天` : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="产地">{product.origin || '-'}</Descriptions.Item>
            </Descriptions>

            <Divider />

            <div style={{ display: 'flex', alignItems: 'center', gap: 16, marginBottom: 24 }}>
              <span>购买数量：</span>
              <InputNumber
                min={product.minOrderQty || 1}
                max={product.stock}
                value={quantity}
                onChange={setQuantity}
                addonAfter={product.unit}
              />
              <span style={{ color: '#999' }}>库存：{product.stock}</span>
            </div>

            <Space size="middle">
              <Button
                type="primary"
                size="large"
                icon={<ShoppingCartOutlined />}
                onClick={handleAddToCart}
                disabled={product.stock <= 0 || product.status !== 'ON_SALE'}
              >
                加入购物车
              </Button>
              <Button
                size="large"
                onClick={handleBuyNow}
                disabled={product.stock <= 0 || product.status !== 'ON_SALE'}
              >
                立即购买
              </Button>
            </Space>
          </Col>
        </Row>
      </Card>

      <Card style={{ marginTop: 16 }}>
        <Tabs defaultActiveKey="detail" items={tabItems} />
      </Card>
    </div>
  )
}

export default ProductDetailPage
