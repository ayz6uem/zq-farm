import React from 'react'
import {
  Card,
  Row,
  Col,
  Statistic,
  Table,
  Tag,
  Button,
  Space,
  Timeline,
} from 'antd'
import {
  ShoppingCartOutlined,
  EyeOutlined,
  CheckCircleOutlined,
  ClockCircleOutlined,
  DollarOutlined,
  ShopOutlined,
  BarChartOutlined,
} from '@ant-design/icons'
import { useQuery } from 'react-query'
import { statsApi, orderApi, productApi } from '../../services/api'

function DashboardPage() {
  const { data: statsData } = useQuery('stats', () => statsApi.getAll(), {
    staleTime: 60000,
  })

  const { data: ordersData } = useQuery('recentOrders', () =>
    orderApi.getMyList({ pageNum: 1, pageSize: 5 })
  )

  const { data: productsData } = useQuery('farmProducts', () =>
    productApi.getList({ pageNum: 1, pageSize: 5 })
  )

  const stats = statsData?.data || {}
  const recentOrders = ordersData?.data?.records || []
  const recentProducts = productsData?.data?.records || []

  const orderStatusColors = {
    PENDING: 'orange',
    CONFIRMED: 'blue',
    PACKING: 'processing',
    SHIPPED: 'cyan',
    DELIVERED: 'success',
    CANCELLED: 'default',
  }

  const orderStatusLabels = {
    PENDING: '待确认',
    CONFIRMED: '已确认',
    PACKING: '待发货',
    SHIPPED: '已发货',
    DELIVERED: '已完成',
    CANCELLED: '已取消',
  }

  const orderColumns = [
    {
      title: '订单号',
      dataIndex: 'orderNo',
      key: 'orderNo',
      render: (text) => <span style={{ fontFamily: 'monospace' }}>{text}</span>,
    },
    {
      title: '收货人',
      dataIndex: 'customerName',
      key: 'customerName',
    },
    {
      title: '金额',
      dataIndex: 'totalAmount',
      key: 'totalAmount',
      render: (amount) => <span style={{ color: '#ff4d4f', fontWeight: 500 }}>¥{amount}</span>,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => <Tag color={orderStatusColors[status]}>{orderStatusLabels[status]}</Tag>,
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} size="small">
            详情
          </Button>
          {record.status === 'PACKING' && (
            <Button type="primary" size="small" icon={<CheckCircleOutlined />}>
              发货
            </Button>
          )}
        </Space>
      ),
    },
  ]

  const productColumns = [
    {
      title: '产品名称',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '价格',
      dataIndex: 'price',
      key: 'price',
      render: (price) => <span style={{ color: '#ff4d4f' }}>¥{price}</span>,
    },
    {
      title: '库存',
      dataIndex: 'stock',
      key: 'stock',
      render: (stock) => (
        <Tag color={stock > 0 ? 'green' : 'red'}>{stock > 0 ? stock : '缺货'}</Tag>
      ),
    },
    {
      title: '已售',
      dataIndex: 'salesCount',
      key: 'salesCount',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const statusMap = {
          PRE_SALE: { color: 'blue', text: '预售' },
          ON_SALE: { color: 'green', text: '在售' },
          SOLD_OUT: { color: 'orange', text: '售罄' },
          OFF_SHELF: { color: 'default', text: '下架' },
        }
        const s = statusMap[status] || { color: 'default', text: status }
        return <Tag color={s.color}>{s.text}</Tag>
      },
    },
  ]

  const timelineItems = [
    {
      color: 'green',
      children: (
        <div>
          <div style={{ fontWeight: 500 }}>新订单 O202401150001</div>
          <div style={{ color: '#999', fontSize: 12 }}>金额 ¥268.00</div>
        </div>
      ),
    },
    {
      color: 'blue',
      children: (
        <div>
          <div style={{ fontWeight: 500 }}>产品「有机苹果」上架成功</div>
          <div style={{ color: '#999', fontSize: 12 }}>库存 1000kg</div>
        </div>
      ),
    },
    {
      color: 'processing',
      children: (
        <div>
          <div style={{ fontWeight: 500 }}>订单 O202401140002 发货</div>
          <div style={{ color: '#999', fontSize: 12 }}>顺丰速运 SF123456789</div>
        </div>
      ),
    },
    {
      children: (
        <div>
          <div style={{ fontWeight: 500 }}>生成溯源码 1000 个</div>
          <div style={{ color: '#999', fontSize: 12 }}>批次 BATCH20240114</div>
        </div>
      ),
    },
  ]

  return (
    <div>
      <div className="page-header">
        <h2 className="page-title">工作台</h2>
        <p className="page-desc">欢迎回来，查看您的农场运营数据</p>
      </div>

      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="今日订单"
              value={stats.todayOrders || 12}
              prefix={<ShoppingCartOutlined style={{ color: '#1890ff' }} />}
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="待发货"
              value={stats.pendingShipments || 5}
              prefix={<ClockCircleOutlined style={{ color: '#fa8c16' }} />}
              valueStyle={{ color: '#fa8c16' }}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="今日销售额"
              value={stats.todaySales || 3580}
              prefix={<DollarOutlined style={{ color: '#52c41a' }} />}
              valueStyle={{ color: '#52c41a' }}
              precision={2}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="在售产品"
              value={stats.activeProducts || 8}
              prefix={<ShopOutlined style={{ color: '#722ed1' }} />}
              valueStyle={{ color: '#722ed1' }}
            />
          </Card>
        </Col>
      </Row>

      <Row gutter={24}>
        <Col span={16}>
          <Card
            title="📋 最近订单"
            extra={
              <Button type="link" size="small">
                查看全部
              </Button>
            }
            style={{ marginBottom: 24 }}
          >
            <Table
              columns={orderColumns}
              dataSource={recentOrders}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>

          <Card
            title="🛒 产品列表"
            extra={
              <Button type="primary" size="small" icon={<ShopOutlined />}>
                发布产品
              </Button>
            }
          >
            <Table
              columns={productColumns}
              dataSource={recentProducts}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>
        </Col>

        <Col span={8}>
          <Card title="📰 最近动态" style={{ position: 'sticky', top: 24 }}>
            <Timeline items={timelineItems} />
          </Card>

          <Card title="📊 快捷入口" style={{ marginTop: 16 }}>
            <Row gutter={[8, 8]}>
              <Col span={12}>
                <Button block icon={<ShoppingCartOutlined />}>
                  订单管理
                </Button>
              </Col>
              <Col span={12}>
                <Button block icon={<ShopOutlined />}>
                  产品管理
                </Button>
              </Col>
              <Col span={12}>
                <Button block icon={<BarChartOutlined />}>
                  溯源码管理
                </Button>
              </Col>
              <Col span={12}>
                <Button block icon={<DollarOutlined />}>
                  数据统计
                </Button>
              </Col>
            </Row>
          </Card>
        </Col>
      </Row>
    </div>
  )
}

export default DashboardPage
