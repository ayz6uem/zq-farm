import React, { useState } from 'react'
import {
  Card,
  Form,
  Input,
  Select,
  Button,
  Table,
  Row,
  Col,
  Divider,
  Space,
  message,
} from 'antd'
import { ArrowLeftOutlined, CheckCircleOutlined } from '@ant-design/icons'
import { useNavigate, Link } from 'react-router-dom'
import { useCartStore } from '../store'
import { orderApi } from '../services/api'

const { TextArea } = Input
const { Option } = Select

function CheckoutPage() {
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)
  const [form] = Form.useForm()
  const { items, getTotal, clearCart } = useCartStore()

  const totalAmount = getTotal()
  const shippingFee = totalAmount >= 99 ? 0 : 10

  const onFinish = async (values) => {
    setLoading(true)
    try {
      const orderData = {
        customerName: values.name,
        customerPhone: values.phone,
        shippingAddress: JSON.stringify({
          province: values.province,
          city: values.city,
          district: values.district,
          address: values.address,
        }),
        items: items.map((item) => ({
          productId: item.productId,
          productName: item.productName,
          quantity: item.quantity,
          unitPrice: item.unitPrice,
          unit: item.unit,
        })),
        totalAmount: totalAmount + shippingFee,
        shippingFee: shippingFee,
      }

      const result = await orderApi.create(orderData)
      clearCart()
      message.success('下单成功')
      navigate('/orders')
    } catch (error) {
      message.error(error.message || '下单失败')
    } finally {
      setLoading(false)
    }
  }

  const columns = [
    {
      title: '商品',
      dataIndex: 'productName',
      key: 'productName',
      render: (text, record) => (
        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          <img
            src={
              record.productImage ||
              'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=organic%20product%20placeholder&image_size=square'
            }
            alt={text}
            style={{ width: 50, height: 50, objectFit: 'cover', borderRadius: 4 }}
          />
          <div>{text}</div>
        </div>
      ),
    },
    {
      title: '单价',
      dataIndex: 'unitPrice',
      key: 'unitPrice',
      render: (price) => <span>¥{price}</span>,
    },
    {
      title: '数量',
      dataIndex: 'quantity',
      key: 'quantity',
    },
    {
      title: '小计',
      key: 'subtotal',
      render: (_, record) => <span>¥{(record.unitPrice * record.quantity).toFixed(2)}</span>,
    },
  ]

  if (items.length === 0) {
    return (
      <Card>
        <div style={{ textAlign: 'center', padding: 48 }}>
          <p>购物车为空，请先添加商品</p>
          <Link to="/products">
            <Button type="primary" style={{ marginTop: 16 }}>
              去选购
            </Button>
          </Link>
        </div>
      </Card>
    )
  }

  return (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Link to="/cart">
          <Button icon={<ArrowLeftOutlined />}>返回购物车</Button>
        </Link>
      </div>

      <Row gutter={24}>
        <Col span={16}>
          <Card title="📦 收货地址" style={{ marginBottom: 16 }}>
            <Form form={form} layout="vertical" onFinish={onFinish}>
              <Row gutter={16}>
                <Col span={8}>
                  <Form.Item
                    name="province"
                    label="省份"
                    rules={[{ required: true, message: '请选择省份' }]}
                  >
                    <Select placeholder="请选择省份">
                      <Option value="广东省">广东省</Option>
                      <Option value="浙江省">浙江省</Option>
                      <Option value="江苏省">江苏省</Option>
                      <Option value="山东省">山东省</Option>
                      <Option value="四川省">四川省</Option>
                      <Option value="湖南省">湖南省</Option>
                      <Option value="湖北省">湖北省</Option>
                      <Option value="河南省">河南省</Option>
                      <Option value="河北省">河北省</Option>
                      <Option value="陕西省">陕西省</Option>
                      <Option value="福建省">福建省</Option>
                    </Select>
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item
                    name="city"
                    label="城市"
                    rules={[{ required: true, message: '请选择城市' }]}
                  >
                    <Select placeholder="请选择城市">
                      <Option value="深圳市">深圳市</Option>
                      <Option value="广州市">广州市</Option>
                      <Option value="杭州市">杭州市</Option>
                      <Option value="南京市">南京市</Option>
                      <Option value="成都市">成都市</Option>
                      <Option value="长沙市">长沙市</Option>
                      <Option value="武汉市">武汉市</Option>
                      <Option value="郑州市">郑州市</Option>
                      <Option value="石家庄市">石家庄市</Option>
                      <Option value="西安市">西安市</Option>
                      <Option value="福州市">福州市</Option>
                    </Select>
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item
                    name="district"
                    label="区县"
                    rules={[{ required: true, message: '请选择区县' }]}
                  >
                    <Input placeholder="请输入区县" />
                  </Form.Item>
                </Col>
              </Row>

              <Form.Item
                name="address"
                label="详细地址"
                rules={[{ required: true, message: '请输入详细地址' }]}
              >
                <TextArea rows={3} placeholder="请输入详细地址" />
              </Form.Item>

              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item
                    name="name"
                    label="收货人姓名"
                    rules={[{ required: true, message: '请输入收货人姓名' }]}
                  >
                    <Input placeholder="请输入收货人姓名" />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item
                    name="phone"
                    label="联系电话"
                    rules={[
                      { required: true, message: '请输入联系电话' },
                      { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号' },
                    ]}
                  >
                    <Input placeholder="请输入联系电话" />
                  </Form.Item>
                </Col>
              </Row>
            </Form>
          </Card>

          <Card title="🛒 订单商品">
            <Table
              columns={columns}
              dataSource={items}
              rowKey="productId"
              pagination={false}
            />
          </Card>
        </Col>

        <Col span={8}>
          <Card title="💰 订单汇总" style={{ position: 'sticky', top: 24 }}>
            <div style={{ marginBottom: 16 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 12 }}>
                <span>商品总价</span>
                <span>¥{totalAmount.toFixed(2)}</span>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 12 }}>
                <span>运费</span>
                <span>{shippingFee === 0 ? '免运费' : `¥${shippingFee}`}</span>
              </div>
              {shippingFee > 0 && (
                <div style={{ color: '#52c41a', fontSize: 12, marginBottom: 12 }}>
                  再购买 ¥{(99 - totalAmount).toFixed(2)} 即可免运费
                </div>
              )}
              <Divider />
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <span style={{ fontSize: 16, fontWeight: 500 }}>应付金额</span>
                <span style={{ color: '#ff4d4f', fontSize: 24, fontWeight: 600 }}>
                  ¥{(totalAmount + shippingFee).toFixed(2)}
                </span>
              </div>
            </div>

            <Button
              type="primary"
              size="large"
              block
              icon={<CheckCircleOutlined />}
              loading={loading}
              onClick={() => form.submit()}
            >
              提交订单
            </Button>

            <div style={{ marginTop: 16, fontSize: 12, color: '#999' }}>
              <p>📦 配送方式：顺丰速运</p>
              <p>⏰ 预计送达：3-5个工作日</p>
              <p>💰 支持方式：在线支付</p>
            </div>
          </Card>
        </Col>
      </Row>
    </div>
  )
}

export default CheckoutPage
