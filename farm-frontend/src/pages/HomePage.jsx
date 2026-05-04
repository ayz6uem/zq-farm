import React from 'react'
import { Card, Row, Col, Button, Typography, Tag, Statistic, Space } from 'antd'
import { ShoppingOutlined, SearchOutlined, BarChartOutlined, ShopOutlined } from '@ant-design/icons'
import { Link } from 'react-router-dom'

const { Title, Text } = Typography

function HomePage() {
  const stats = [
    { title: '溯源农场', value: '128', icon: <ShopOutlined style={{ color: '#52c41a' }} /> },
    { title: '可追溯产品', value: '356', icon: <ShoppingOutlined style={{ color: '#1890ff' }} /> },
    { title: '本月溯源查询', value: '12,580', icon: <SearchOutlined style={{ color: '#722ed1' }} /> },
    { title: '订单完成量', value: '8,920', icon: <BarChartOutlined style={{ color: '#fa8c16' }} /> },
  ]

  const featuredProducts = [
    { id: 1, name: '有机红富士苹果', farm: '洛川有机农场', price: '15.80', unit: '元/斤', image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20red%20apple%20fruit%20organic%20farm&image_size=square' },
    { id: 2, name: '五常稻花香大米', farm: '五常水稻种植基地', price: '8.50', unit: '元/斤', image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=premium%20rice%20grains%20organic%20agriculture&image_size=square' },
    { id: 3, name: '散养土鸡', farm: '山林生态养殖场', price: '128.00', unit: '元/只', image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=free%20range%20chicken%20farm%20organic&image_size=square' },
    { id: 4, name: '有机绿茶', farm: '黄山茶园', price: '268.00', unit: '元/斤', image: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=organic%20green%20tea%20leaves%20tea%20plantation&image_size=square' },
  ]

  const categories = [
    { name: '粮食谷物', icon: '🌾', count: 45 },
    { name: '新鲜水果', icon: '🍎', count: 68 },
    { name: '时令蔬菜', icon: '🥬', count: 52 },
    { name: '畜禽肉类', icon: '🥩', count: 36 },
    { name: '水产海鲜', icon: '🦐', count: 24 },
    { name: '有机茶品', icon: '🍵', count: 18 },
  ]

  return (
    <div>
      <Card
        style={{
          marginBottom: 24,
          background: 'linear-gradient(135deg, #52c41a 0%, #389e0d 100%)',
          color: '#fff',
        }}
        bordered={false}
      >
        <Row align="middle">
          <Col span={12}>
            <Title level={2} style={{ color: '#fff', marginBottom: 16 }}>
              农产品产地溯源系统
            </Title>
            <Text style={{ color: 'rgba(255,255,255,0.9)', fontSize: 16, display: 'block', marginBottom: 24 }}>
              每一份食材都有迹可循，让您吃得安心、放心
            </Text>
            <Space size="middle">
              <Link to="/trace">
                <Button type="primary" size="large" icon={<SearchOutlined />}>
                  溯源查询
                </Button>
              </Link>
              <Link to="/products">
                <Button size="large" style={{ background: '#fff', color: '#52c41a' }}>
                  浏览产品
                </Button>
              </Link>
            </Space>
          </Col>
          <Col span={12} style={{ textAlign: 'center' }}>
            <img
              src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20organic%20vegetables%20fruits%20farm%20harvest%20healthy%20food&image_size=landscape_4_3"
              alt="农产品"
              style={{ maxWidth: '80%', borderRadius: 8 }}
            />
          </Col>
        </Row>
      </Card>

      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        {stats.map((stat, index) => (
          <Col span={6} key={index}>
            <Card hoverable>
              <Statistic
                title={<Text type="secondary">{stat.title}</Text>}
                value={stat.value}
                prefix={stat.icon}
                valueStyle={{ color: '#52c41a' }}
              />
            </Card>
          </Col>
        ))}
      </Row>

      <Card title="产品分类" style={{ marginBottom: 24 }}>
        <Row gutter={[16, 16]}>
          {categories.map((cat, index) => (
            <Col span={4} key={index}>
              <Card hoverable className="card-hover" style={{ textAlign: 'center' }}>
                <div style={{ fontSize: 32, marginBottom: 8 }}>{cat.icon}</div>
                <div style={{ fontWeight: 500 }}>{cat.name}</div>
                <div style={{ fontSize: 12, color: '#999' }}>{cat.count} 款产品</div>
              </Card>
            </Col>
          ))}
        </Row>
      </Card>

      <Card
        title="精选产地直供"
        extra={
          <Link to="/products">
            <Button type="link">查看全部</Button>
          </Link>
        }
      >
        <Row gutter={[16, 16]}>
          {featuredProducts.map((product) => (
            <Col span={6} key={product.id}>
              <Link to={`/products/${product.id}`}>
                <Card
                  hoverable
                  className="card-hover product-card"
                  cover={
                    <img
                      alt={product.name}
                      src={product.image}
                      className="product-image"
                    />
                  }
                >
                  <Card.Meta
                    title={product.name}
                    description={
                      <div>
                        <div className="farm-info">
                          <ShopOutlined /> {product.farm}
                        </div>
                        <div style={{ marginTop: 8 }}>
                          <span className="price-tag">¥{product.price}</span>
                          <span style={{ color: '#999', fontSize: 12, marginLeft: 4 }}>
                            {product.unit}
                          </span>
                        </div>
                      </div>
                    }
                  />
                </Card>
              </Link>
            </Col>
          ))}
        </Row>
      </Card>
    </div>
  )
}

export default HomePage
