import React from 'react'
import {
  Table,
  Card,
  Button,
  InputNumber,
  Empty,
  Space,
  Typography,
  Tag,
  Row,
  Col,
  Divider,
  Popconfirm,
  message,
} from 'antd'
import { DeleteOutlined, ArrowRightOutlined } from '@ant-design/icons'
import { useNavigate, Link } from 'react-router-dom'
import { useCartStore } from '../store'

const { Text, Title } = Typography

function CartPage() {
  const navigate = useNavigate()
  const { items, updateQuantity, removeItem, getTotal, clearCart } = useCartStore()

  const handleCheckout = () => {
    if (items.length === 0) {
      message.warning('购物车为空')
      return
    }
    navigate('/checkout')
  }

  const columns = [
    {
      title: '商品',
      dataIndex: 'productName',
      key: 'productName',
      render: (text, record) => (
        <Link to={`/products/${record.productId}`}>
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <img
              src={
                record.productImage ||
                'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=organic%20product%20placeholder&image_size=square'
              }
              alt={text}
              style={{ width: 60, height: 60, objectFit: 'cover', borderRadius: 4 }}
            />
            <div>
              <div style={{ fontWeight: 500 }}>{text}</div>
              <div style={{ color: '#999', fontSize: 12 }}>
                单价：¥{record.unitPrice}/{record.unit}
              </div>
            </div>
          </div>
        </Link>
      ),
    },
    {
      title: '单价',
      dataIndex: 'unitPrice',
      key: 'unitPrice',
      render: (price) => <span style={{ color: '#ff4d4f', fontWeight: 500 }}>¥{price}</span>,
    },
    {
      title: '数量',
      dataIndex: 'quantity',
      key: 'quantity',
      render: (quantity, record) => (
        <InputNumber
          min={1}
          value={quantity}
          onChange={(val) => updateQuantity(record.productId, val)}
        />
      ),
    },
    {
      title: '小计',
      key: 'subtotal',
      render: (_, record) => (
        <span style={{ color: '#ff4d4f', fontWeight: 600, fontSize: 16 }}>
          ¥{(record.unitPrice * record.quantity).toFixed(2)}
        </span>
      ),
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Popconfirm
          title="确定要删除这件商品吗？"
          onConfirm={() => {
            removeItem(record.productId)
            message.success('已删除')
          }}
        >
          <Button type="text" danger icon={<DeleteOutlined />}>
            删除
          </Button>
        </Popconfirm>
      ),
    },
  ]

  if (items.length === 0) {
    return (
      <Card>
        <Empty
          description="购物车是空的"
          style={{ padding: '48px 0' }}
        >
          <Link to="/products">
            <Button type="primary">去逛逛</Button>
          </Link>
        </Empty>
      </Card>
    )
  }

  const totalAmount = getTotal()

  return (
    <div>
      <Card title="🛒 我的购物车" style={{ marginBottom: 16 }}>
        <Table
          columns={columns}
          dataSource={items}
          rowKey="productId"
          pagination={false}
        />
      </Card>

      <Card>
        <Row justify="end">
          <Col span={10}>
            <div style={{ textAlign: 'right' }}>
              <div style={{ marginBottom: 16 }}>
                <Text>商品数量：</Text>
                <Tag color="blue" style={{ fontSize: 14, padding: '4px 12px' }}>
                  {items.reduce((sum, item) => sum + item.quantity, 0)} 件
                </Tag>
              </div>
              <Divider />
              <div style={{ marginBottom: 16 }}>
                <Text style={{ fontSize: 16 }}>商品总价：</Text>
                <Text style={{ color: '#ff4d4f', fontSize: 24, fontWeight: 600 }}>
                  ¥{totalAmount.toFixed(2)}
                </Text>
              </div>
              <Space size="middle">
                <Popconfirm
                  title="确定要清空购物车吗？"
                  onConfirm={() => {
                    clearCart()
                    message.success('购物车已清空')
                  }}
                >
                  <Button>清空购物车</Button>
                </Popconfirm>
                <Button
                  type="primary"
                  size="large"
                  icon={<ArrowRightOutlined />}
                  onClick={handleCheckout}
                >
                  去结算
                </Button>
              </Space>
            </div>
          </Col>
        </Row>
      </Card>
    </div>
  )
}

export default CartPage
