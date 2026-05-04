import React from 'react'
import {
  Card,
  Row,
  Col,
  Statistic,
  Table,
  Tag,
  Space,
  Button,
} from 'antd'
import {
  ShopOutlined,
  ShoppingCartOutlined,
  SearchOutlined,
  BarChartOutlined,
  EyeOutlined,
} from '@ant-design/icons'
import { useQuery } from 'react-query'
import { statsApi, productApi, farmApi } from '../../services/api'
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
} from 'recharts'

function AdminDashboardPage() {
  const { data: statsData } = useQuery('adminStats', () => statsApi.getAll(), {
    staleTime: 60000,
  })

  const { data: categoryData } = useQuery('categoryDistribution', () =>
    statsApi.getCategoryDistribution()
  )

  const stats = statsData?.data || {}
  const categories = categoryData?.data || []

  const COLORS = ['#0088FE', '#00C49F', '#FFBB28', '#FF8042', '#8884d8', '#82ca9d', '#ffc658']

  const pieData = categories.map((item, index) => ({
    name: item.category || `分类${index + 1}`,
    value: item.count || 0,
  }))

  const barData = [
    { name: '1月', 订单: 400, 溯源: 240 },
    { name: '2月', 订单: 300, 溯源: 139 },
    { name: '3月', 订单: 200, 溯源: 980 },
    { name: '4月', 订单: 278, 溯源: 390 },
    { name: '5月', 订单: 189, 溯源: 480 },
    { name: '6月', 订单: 239, 溯源: 380 },
  ]

  const farmColumns = [
    {
      title: '农场名称',
      dataIndex: 'name',
      key: 'name',
      render: (text) => <span style={{ fontWeight: 500 }}>{text}</span>,
    },
    {
      title: '农场类型',
      dataIndex: 'farmType',
      key: 'farmType',
    },
    {
      title: '认证类型',
      dataIndex: 'certification',
      key: 'certification',
      render: (cert) => {
        switch (cert) {
          case 'ORGANIC':
            return <Tag color="green">有机认证</Tag>
          case 'GREEN':
            return <Tag color="blue">绿色认证</Tag>
          default:
            return <Tag>无认证</Tag>
        }
      },
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        switch (status) {
          case 'APPROVED':
            return <Tag color="success">已通过</Tag>
          case 'PENDING':
            return <Tag color="warning">待审核</Tag>
          case 'SUSPENDED':
            return <Tag color="error">已暂停</Tag>
          default:
            return <Tag>{status}</Tag>
        }
      },
    },
    {
      title: '操作',
      key: 'action',
      render: () => (
        <Button type="link" icon={<EyeOutlined />} size="small">
          查看
        </Button>
      ),
    },
  ]

  const orderColumns = [
    {
      title: '订单号',
      dataIndex: 'orderNo',
      key: 'orderNo',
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
      render: (status) => {
        const colors = {
          PENDING: 'orange',
          CONFIRMED: 'blue',
          DELIVERED: 'success',
          CANCELLED: 'default',
        }
        return <Tag color={colors[status] || 'default'}>{status}</Tag>
      },
    },
  ]

  return (
    <div>
      <div className="page-header">
        <h2 className="page-title">📊 管理工作台</h2>
        <p className="page-desc">平台运营数据概览</p>
      </div>

      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="农场总数"
              value={stats.totalFarms || 128}
              prefix={<ShopOutlined style={{ color: '#52c41a' }} />}
              valueStyle={{ color: '#52c41a' }}
            />
            <div style={{ marginTop: 8, display: 'flex', gap: 8 }}>
              <Tag color="success">已通过 112</Tag>
              <Tag color="warning">待审核 16</Tag>
            </div>
          </Card>
        </Col>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="产品总数"
              value={stats.totalProducts || 356}
              prefix={<ShoppingCartOutlined style={{ color: '#1890ff' }} />}
              valueStyle={{ color: '#1890ff' }}
            />
            <div style={{ marginTop: 8, display: 'flex', gap: 8 }}>
              <Tag color="success">在售 289</Tag>
              <Tag color="default">下架 67</Tag>
            </div>
          </Card>
        </Col>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="本月订单"
              value={stats.monthlyOrders || 2580}
              prefix={<ShoppingCartOutlined style={{ color: '#722ed1' }} />}
              valueStyle={{ color: '#722ed1' }}
            />
            <div style={{ marginTop: 8, color: '#999', fontSize: 12 }}>
              较上月增长 12.5%
            </div>
          </Card>
        </Col>
        <Col span={6}>
          <Card hoverable>
            <Statistic
              title="本月溯源查询"
              value={stats.monthlyTraceQueries || 15680}
              prefix={<SearchOutlined style={{ color: '#fa8c16' }} />}
              valueStyle={{ color: '#fa8c16' }}
            />
            <div style={{ marginTop: 8, color: '#999', fontSize: 12 }}>
              较上月增长 28.3%
            </div>
          </Card>
        </Col>
      </Row>

      <Row gutter={24}>
        <Col span={16}>
          <Card title="📈 订单与溯源查询趋势" style={{ marginBottom: 24 }}>
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={barData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Bar dataKey="订单" fill="#1890ff" />
                <Bar dataKey="溯源" fill="#52c41a" />
              </BarChart>
            </ResponsiveContainer>
          </Card>

          <Card title="📋 最近订单">
            <Table
              columns={orderColumns}
              dataSource={[
                { id: 1, orderNo: 'ORD202401150001', customerName: '张三', totalAmount: 268.00, status: 'DELIVERED' },
                { id: 2, orderNo: 'ORD202401150002', customerName: '李四', totalAmount: 156.50, status: 'SHIPPED' },
                { id: 3, orderNo: 'ORD202401150003', customerName: '王五', totalAmount: 420.00, status: 'PENDING' },
                { id: 4, orderNo: 'ORD202401150004', customerName: '赵六', totalAmount: 89.90, status: 'CONFIRMED' },
              ]}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>
        </Col>

        <Col span={8}>
          <Card title="📊 产品品类分布" style={{ position: 'sticky', top: 24 }}>
            {pieData.length > 0 ? (
              <ResponsiveContainer width="100%" height={250}>
                <PieChart>
                  <Pie
                    data={pieData}
                    cx="50%"
                    cy="50%"
                    labelLine={false}
                    label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                    outerRadius={80}
                    fill="#8884d8"
                    dataKey="value"
                  >
                    {pieData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            ) : (
              <div style={{ textAlign: 'center', padding: 40, color: '#999' }}>
                暂无数据
              </div>
            )}
          </Card>

          <Card title="🏠 待审核农场" style={{ marginTop: 16 }}>
            <Table
              columns={farmColumns}
              dataSource={[
                { id: 1, name: '绿谷有机农场', farmType: 'CROP', certification: 'ORGANIC', status: 'PENDING' },
                { id: 2, name: '山林生态养殖场', farmType: 'LIVESTOCK', certification: 'NONE', status: 'PENDING' },
              ]}
              rowKey="id"
              pagination={false}
              size="small"
            />
          </Card>
        </Col>
      </Row>
    </div>
  )
}

export default AdminDashboardPage
