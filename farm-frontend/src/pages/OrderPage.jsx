import React, { useState } from 'react'
import {
  Card,
  Table,
  Tag,
  Button,
  Tabs,
  Empty,
  Spin,
  Space,
  Descriptions,
  Modal,
  Timeline,
  Input,
  message,
} from 'antd'
import {
  TruckOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  EyeOutlined,
} from '@ant-design/icons'
import { useQuery } from 'react-query'
import { orderApi } from '../services/api'
import { useUserStore } from '../store'

function OrderPage() {
  const [activeTab, setActiveTab] = useState('all')
  const [selectedOrder, setSelectedOrder] = useState(null)
  const [detailModalVisible, setDetailModalVisible] = useState(false)
  const { userId } = useUserStore()

  const { data, isLoading, refetch } = useQuery(
    ['orders', activeTab, userId],
    () =>
      orderApi.getMyList({
        status: activeTab === 'all' ? undefined : activeTab,
      }),
    { enabled: !!userId }
  )

  const orders = data?.data?.records || []

  const statusLabels = {
    PENDING: '待确认',
    CONFIRMED: '已确认',
    PACKING: '待发货',
    SHIPPED: '已发货',
    DELIVERED: '已完成',
    CANCELLED: '已取消',
    REFUNDED: '已退款',
  }

  const statusColors = {
    PENDING: 'orange',
    CONFIRMED: 'blue',
    PACKING: 'processing',
    SHIPPED: 'cyan',
    DELIVERED: 'success',
    CANCELLED: 'default',
    REFUNDED: 'default',
  }

  const tabItems = [
    { key: 'all', label: '全部订单' },
    { key: 'PENDING', label: '待确认' },
    { key: 'CONFIRMED', label: '已确认' },
    { key: 'PACKING', label: '待发货' },
    { key: 'SHIPPED', label: '已发货' },
    { key: 'DELIVERED', label: '已完成' },
  ]

  const handleViewDetail = (order) => {
    setSelectedOrder(order)
    setDetailModalVisible(true)
  }

  const handleConfirmDelivery = async (orderId) => {
    try {
      await orderApi.deliver(orderId)
      message.success('确认收货成功')
      refetch()
    } catch (error) {
      message.error(error.message || '操作失败')
    }
  }

  const handleCancelOrder = async (orderId) => {
    Modal.confirm({
      title: '确定要取消订单吗？',
      content: '取消后将无法恢复，库存将返还给商家。',
      okText: '确认取消',
      okType: 'danger',
      cancelText: '再想想',
      onOk: async () => {
        try {
          await orderApi.cancel(orderId)
          message.success('订单已取消')
          refetch()
        } catch (error) {
          message.error(error.message || '取消失败')
        }
      },
    })
  }

  const handleReview = (order) => {
    Modal.confirm({
      title: '订单评价',
      content: (
        <div>
          <div style={{ marginBottom: 16 }}>
            <div style={{ marginBottom: 8 }}>评分</div>
            <Input.TextArea
              placeholder="请输入评价内容（1-5星）"
              rows={4}
              id="reviewContent"
            />
          </div>
        </div>
      ),
      onOk: async () => {
        const content = document.getElementById('reviewContent')?.value
        try {
          await orderApi.review(order.id, {
            rating: 5,
            content,
          })
          message.success('评价成功')
        } catch (error) {
          message.error(error.message || '评价失败')
        }
      },
    })
  }

  const columns = [
    {
      title: '订单信息',
      key: 'orderInfo',
      width: 250,
      render: (_, record) => (
        <div>
          <div style={{ fontWeight: 500 }}>订单号：{record.orderNo}</div>
          <div style={{ color: '#999', fontSize: 12, marginTop: 4 }}>
            下单时间：{record.createdAt}
          </div>
        </div>
      ),
    },
    {
      title: '收货人',
      dataIndex: 'customerName',
      key: 'customerName',
      render: (name, record) => (
        <div>
          <div>{name}</div>
          <div style={{ color: '#999', fontSize: 12 }}>{record.customerPhone}</div>
        </div>
      ),
    },
    {
      title: '订单金额',
      dataIndex: 'totalAmount',
      key: 'totalAmount',
      render: (amount, record) => (
        <div>
          <div style={{ color: '#ff4d4f', fontWeight: 600 }}>¥{amount}</div>
          {record.shippingFee > 0 && (
            <div style={{ color: '#999', fontSize: 12 }}>含运费 ¥{record.shippingFee}</div>
          )}
        </div>
      ),
    },
    {
      title: '订单状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => <Tag color={statusColors[status]}>{statusLabels[status]}</Tag>,
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => handleViewDetail(record)}>
            详情
          </Button>
          {record.status === 'SHIPPED' && (
            <Button
              type="primary"
              size="small"
              icon={<CheckCircleOutlined />}
              onClick={() => handleConfirmDelivery(record.id)}
            >
              确认收货
            </Button>
          )}
          {['PENDING', 'CONFIRMED', 'PACKING'].includes(record.status) && (
            <Button
              danger
              size="small"
              icon={<CloseCircleOutlined />}
              onClick={() => handleCancelOrder(record.id)}
            >
              取消订单
            </Button>
          )}
          {record.status === 'DELIVERED' && (
            <Button type="link" onClick={() => handleReview(record)}>
              评价
            </Button>
          )}
        </Space>
      ),
    },
  ]

  const getStatusTimeline = (order) => {
    const items = []

    if (order.createdAt) {
      items.push({
        color: 'green',
        children: (
          <div>
            <div style={{ fontWeight: 500 }}>订单创建</div>
            <div style={{ color: '#999', fontSize: 12 }}>{order.createdAt}</div>
          </div>
        ),
      })
    }

    if (order.status !== 'PENDING' && order.status !== 'CANCELLED') {
      items.push({
        color: 'green',
        children: (
          <div>
            <div style={{ fontWeight: 500 }}>订单已确认</div>
          </div>
        ),
      })
    }

    if (['PACKING', 'SHIPPED', 'DELIVERED'].includes(order.status)) {
      items.push({
        color: 'green',
        children: (
          <div>
            <div style={{ fontWeight: 500 }}>商品打包中</div>
          </div>
        ),
      })
    }

    if (['SHIPPED', 'DELIVERED'].includes(order.status)) {
      items.push({
        color: order.status === 'DELIVERED' ? 'green' : 'blue',
        dot: <TruckOutlined />,
        children: (
          <div>
            <div style={{ fontWeight: 500 }}>
              商品已发货
              {order.logisticsCompany && ` - ${order.logisticsCompany}`}
            </div>
            {order.trackingNo && (
              <div style={{ color: '#999', fontSize: 12 }}>物流单号：{order.trackingNo}</div>
            )}
            {order.shippedAt && (
              <div style={{ color: '#999', fontSize: 12 }}>发货时间：{order.shippedAt}</div>
            )}
          </div>
        ),
      })
    }

    if (order.status === 'DELIVERED') {
      items.push({
        color: 'green',
        children: (
          <div>
            <div style={{ fontWeight: 500 }}>订单已完成</div>
            {order.deliveredAt && (
              <div style={{ color: '#999', fontSize: 12 }}>收货时间：{order.deliveredAt}</div>
            )}
          </div>
        ),
      })
    }

    if (order.status === 'CANCELLED') {
      items.push({
        color: 'default',
        children: (
          <div>
            <div style={{ fontWeight: 500 }}>订单已取消</div>
          </div>
        ),
      })
    }

    return items
  }

  return (
    <div>
      <Card>
        <Tabs
          activeKey={activeTab}
          onChange={setActiveTab}
          items={tabItems}
        />

        {isLoading ? (
          <div style={{ textAlign: 'center', padding: 48 }}>
            <Spin size="large" />
          </div>
        ) : orders.length === 0 ? (
          <Empty description="暂无订单" style={{ padding: 48 }} />
        ) : (
          <Table
            columns={columns}
            dataSource={orders}
            rowKey="id"
            pagination={{
              pageSize: 10,
              showSizeChanger: true,
              showQuickJumper: true,
              showTotal: (total) => `共 ${total} 条记录`,
            }}
          />
        )}
      </Card>

      <Modal
        title="订单详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={null}
        width={800}
      >
        {selectedOrder && (
          <div>
            <Descriptions bordered column={2} style={{ marginBottom: 16 }}>
              <Descriptions.Item label="订单号">{selectedOrder.orderNo}</Descriptions.Item>
              <Descriptions.Item label="订单状态">
                <Tag color={statusColors[selectedOrder.status]}>
                  {statusLabels[selectedOrder.status]}
                </Tag>
              </Descriptions.Item>
              <Descriptions.Item label="收货人">
                {selectedOrder.customerName}
              </Descriptions.Item>
              <Descriptions.Item label="联系电话">
                {selectedOrder.customerPhone}
              </Descriptions.Item>
              <Descriptions.Item label="订单金额" span={2}>
                <span style={{ color: '#ff4d4f', fontSize: 18, fontWeight: 600 }}>
                  ¥{selectedOrder.totalAmount}
                </span>
                {selectedOrder.shippingFee > 0 && (
                  <span style={{ color: '#999', marginLeft: 8 }}>
                    （含运费 ¥{selectedOrder.shippingFee}）
                  </span>
                )}
              </Descriptions.Item>
              <Descriptions.Item label="创建时间" span={2}>
                {selectedOrder.createdAt}
              </Descriptions.Item>
            </Descriptions>

            <Card title="订单进度" size="small" style={{ marginBottom: 16 }}>
              <Timeline items={getStatusTimeline(selectedOrder)} />
            </Card>

            <Card title="收货地址" size="small" style={{ marginBottom: 16 }}>
              {selectedOrder.shippingAddress && (
                <pre
                  style={{
                    background: '#f5f5f5',
                    padding: 12,
                    borderRadius: 4,
                    whiteSpace: 'pre-wrap',
                    margin: 0,
                  }}
                >
                  {selectedOrder.shippingAddress}
                </pre>
              )}
            </Card>

            <Card title="商品明细" size="small">
              {selectedOrder.items && (
                <pre
                  style={{
                    background: '#f5f5f5',
                    padding: 12,
                    borderRadius: 4,
                    whiteSpace: 'pre-wrap',
                    margin: 0,
                  }}
                >
                  {selectedOrder.items}
                </pre>
              )}
            </Card>
          </div>
        )}
      </Modal>
    </div>
  )
}

export default OrderPage
