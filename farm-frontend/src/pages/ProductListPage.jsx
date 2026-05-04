import React, { useState } from 'react'
import {
  Card,
  Row,
  Col,
  Input,
  Select,
  Button,
  Tag,
  Space,
  Empty,
  Spin,
  Pagination,
  Badge,
} from 'antd'
import { SearchOutlined, ShopOutlined, ShoppingCartOutlined } from '@ant-design/icons'
import { useQuery } from 'react-query'
import { Link } from 'react-router-dom'
import { productApi } from '../services/api'
import { useCartStore } from '../store'

const { Search } = Input
const { Option } = Select

function ProductListPage() {
  const [filters, setFilters] = useState({
    pageNum: 1,
    pageSize: 12,
    category: '',
    status: 'ON_SALE',
    keyword: '',
    province: '',
  })

  const { addItem } = useCartStore()

  const { data, isLoading } = useQuery(
    ['products', filters],
    () => productApi.getList(filters),
    { keepPreviousData: true }
  )

  const products = data?.data?.records || []
  const total = data?.data?.total || 0

  const categories = [
    { value: '', label: '全部分类' },
    { value: 'GRAIN', label: '粮食谷物' },
    { value: 'FRUIT', label: '新鲜水果' },
    { value: 'VEGETABLE', label: '时令蔬菜' },
    { value: 'MEAT', label: '畜禽肉类' },
    { value: 'SEAFOOD', label: '水产海鲜' },
    { value: 'DAIRY', label: '乳制品' },
    { value: 'TEA', label: '有机茶品' },
    { value: 'HONEY', label: '蜂蜜' },
    { value: 'OTHER', label: '其他' },
  ]

  const provinces = [
    { value: '', label: '全部地区' },
    { value: '广东省', label: '广东省' },
    { value: '浙江省', label: '浙江省' },
    { value: '江苏省', label: '江苏省' },
    { value: '山东省', label: '山东省' },
    { value: '四川省', label: '四川省' },
    { value: '湖南省', label: '湖南省' },
    { value: '湖北省', label: '湖北省' },
    { value: '河南省', label: '河南省' },
    { value: '河北省', label: '河北省' },
    { value: '陕西省', label: '陕西省' },
    { value: '云南省', label: '云南省' },
    { value: '福建省', label: '福建省' },
    { value: '江西省', label: '江西省' },
    { value: '安徽省', label: '安徽省' },
    { value: '海南省', label: '海南省' },
  ]

  const getCategoryLabel = (category) => {
    const cat = categories.find((c) => c.value === category)
    return cat?.label || category
  }

  const getStatusBadge = (status) => {
    switch (status) {
      case 'ON_SALE':
        return <Tag color="success">在售</Tag>
      case 'PRE_SALE':
        return <Tag color="blue">预售</Tag>
      case 'SOLD_OUT':
        return <Tag color="warning">已售罄</Tag>
      case 'OFF_SHELF':
        return <Tag color="default">已下架</Tag>
      default:
        return <Tag>{status}</Tag>
    }
  }

  const handleAddToCart = (e, product) => {
    e.stopPropagation()
    e.preventDefault()
    addItem(product, 1)
    message.success('已加入购物车')
  }

  return (
    <div>
      <Card style={{ marginBottom: 16 }}>
        <Space size="middle" wrap>
          <Search
            placeholder="搜索产品名称"
            value={filters.keyword}
            onChange={(e) => setFilters({ ...filters, keyword: e.target.value, pageNum: 1 })}
            onSearch={(value) => setFilters({ ...filters, keyword: value, pageNum: 1 })}
            style={{ width: 250 }}
            allowClear
          />
          <Select
            placeholder="选择分类"
            value={filters.category || undefined}
            onChange={(value) => setFilters({ ...filters, category: value, pageNum: 1 })}
            style={{ width: 150 }}
            allowClear
          >
            {categories.map((cat) => (
              <Option key={cat.value} value={cat.value}>
                {cat.label}
              </Option>
            ))}
          </Select>
          <Select
            placeholder="选择地区"
            value={filters.province || undefined}
            onChange={(value) => setFilters({ ...filters, province: value, pageNum: 1 })}
            style={{ width: 150 }}
            allowClear
          >
            {provinces.map((p) => (
              <Option key={p.value} value={p.value}>
                {p.label}
              </Option>
            ))}
          </Select>
          <Button
            type="primary"
            onClick={() => setFilters({ ...filters, pageNum: 1 })}
            icon={<SearchOutlined />}
          >
            搜索
          </Button>
        </Space>
      </Card>

      {isLoading ? (
        <Card>
          <div style={{ textAlign: 'center', padding: 48 }}>
            <Spin size="large" />
          </div>
        </Card>
      ) : products.length === 0 ? (
        <Card>
          <Empty description="暂无产品" />
        </Card>
      ) : (
        <>
          <Row gutter={[16, 16]}>
            {products.map((product) => (
              <Col span={6} key={product.id}>
                <Card
                  hoverable
                  className="card-hover product-card"
                  cover={
                    <Link to={`/products/${product.id}`}>
                      <img
                        alt={product.name}
                        src={
                          product.images?.[0] ||
                          `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20${encodeURIComponent(
                            product.name
                          )}%20organic%20farm&image_size=square`
                        }
                        className="product-image"
                      />
                    </Link>
                  }
                  actions={[
                    <Button
                      key="cart"
                      type="link"
                      icon={<ShoppingCartOutlined />}
                      onClick={(e) => handleAddToCart(e, product)}
                    >
                      加入购物车
                    </Button>,
                  ]}
                >
                  <Card.Meta
                    title={
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <Link to={`/products/${product.id}`}>{product.name}</Link>
                        {getStatusBadge(product.status)}
                      </div>
                    }
                    description={
                      <div>
                        <Tag color="blue">{getCategoryLabel(product.category)}</Tag>
                        <div className="farm-info" style={{ marginTop: 8 }}>
                          <ShopOutlined /> 产地直供
                        </div>
                        <div style={{ marginTop: 8, display: 'flex', alignItems: 'baseline' }}>
                          <span className="price-tag">¥{product.price}</span>
                          <span style={{ color: '#999', fontSize: 12, marginLeft: 4 }}>
                            /{product.unit}
                          </span>
                          <span style={{ color: '#999', fontSize: 12, marginLeft: 'auto' }}>
                            已售 {product.salesCount || 0}
                          </span>
                        </div>
                      </div>
                    }
                  />
                </Card>
              </Col>
            ))}
          </Row>

          {total > filters.pageSize && (
            <Card style={{ marginTop: 16, textAlign: 'center' }}>
              <Pagination
                current={filters.pageNum}
                pageSize={filters.pageSize}
                total={total}
                showSizeChanger
                showQuickJumper
                showTotal={(total) => `共 ${total} 条记录`}
                onChange={(page, pageSize) =>
                  setFilters({ ...filters, pageNum: page, pageSize })
                }
              />
            </Card>
          )}
        </>
      )}
    </div>
  )
}

export default ProductListPage
