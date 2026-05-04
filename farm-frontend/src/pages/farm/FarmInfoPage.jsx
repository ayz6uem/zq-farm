import React, { useState } from 'react'
import {
  Card,
  Form,
  Input,
  Select,
  Button,
  Upload,
  InputNumber,
  message,
  Descriptions,
  Tag,
  Space,
  Modal,
} from 'antd'
import { PlusOutlined, EditOutlined, SaveOutlined } from '@ant-design/icons'
import { useQuery, useMutation, useQueryClient } from 'react-query'
import { farmApi } from '../../services/api'
import { useFarmStore } from '../../store'

const { TextArea } = Input
const { Option } = Select

function FarmInfoPage() {
  const [form] = Form.useForm()
  const [isEditing, setIsEditing] = useState(false)
  const queryClient = useQueryClient()
  const { currentFarm, setCurrentFarm } = useFarmStore()

  const { data, isLoading } = useQuery(
    ['farm', 1],
    () => farmApi.getById(1),
    {
      onSuccess: (res) => {
        if (res.data) {
          setCurrentFarm(res.data)
          form.setFieldsValue(res.data)
        }
      },
    }
  )

  const farm = currentFarm || data?.data

  const updateMutation = useMutation(
    (values) => farmApi.update(farm.id, values),
    {
      onSuccess: () => {
        message.success('农场信息更新成功')
        setIsEditing(false)
        queryClient.invalidateQueries(['farm', 1])
      },
      onError: (error) => {
        message.error(error.message || '更新失败')
      },
    }
  )

  const handleSubmit = (values) => {
    updateMutation.mutate(values)
  }

  const getStatusBadge = (status) => {
    switch (status) {
      case 'APPROVED':
        return <Tag color="success" className="status-approved">已审核通过</Tag>
      case 'PENDING':
        return <Tag color="warning" className="status-pending">待审核</Tag>
      case 'SUSPENDED':
        return <Tag color="error" className="status-suspended">已暂停</Tag>
      default:
        return <Tag>{status}</Tag>
    }
  }

  const getCertificationLabel = (cert) => {
    const labels = {
      ORGANIC: '有机认证',
      GREEN: '绿色认证',
      GEA_FREE: '无公害认证',
      NONE: '无认证',
    }
    return labels[cert] || cert
  }

  const getFarmTypeLabel = (type) => {
    const labels = {
      CROP: '粮食作物',
      FRUIT: '水果',
      VEGETABLE: '蔬菜',
      LIVESTOCK: '畜牧',
      AQUACULTURE: '水产养殖',
      TEA: '茶叶',
    }
    return labels[type] || type
  }

  const dummyPreview = (
    <div>
      <img
        alt="logo"
        src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=organic%20farm%20logo%20green%20nature&image_size=square"
        style={{ width: '100%' }}
      />
    </div>
  )

  return (
    <div>
      <div className="page-header">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <h2 className="page-title">🏠 农场信息</h2>
            <p className="page-desc">管理您的农场基本信息</p>
          </div>
          {!isEditing && farm && (
            <Button type="primary" icon={<EditOutlined />} onClick={() => setIsEditing(true)}>
              编辑信息
            </Button>
          )}
        </div>
      </div>

      {isLoading ? (
        <Card>
          <div style={{ textAlign: 'center', padding: 48 }}>加载中...</div>
        </Card>
      ) : farm ? (
        <Row gutter={24}>
          <Col span={16}>
            <Card>
              {isEditing ? (
                <Form
                  form={form}
                  layout="vertical"
                  onFinish={handleSubmit}
                  initialValues={farm}
                >
                  <Form.Item
                    name="name"
                    label="农场名称"
                    rules={[{ required: true, message: '请输入农场名称' }]}
                  >
                    <Input placeholder="请输入农场名称" />
                  </Form.Item>

                  <Row gutter={16}>
                    <Col span={12}>
                      <Form.Item
                        name="farmType"
                        label="农场类型"
                        rules={[{ required: true, message: '请选择农场类型' }]}
                      >
                        <Select placeholder="请选择农场类型">
                          <Option value="CROP">粮食作物</Option>
                          <Option value="FRUIT">水果</Option>
                          <Option value="VEGETABLE">蔬菜</Option>
                          <Option value="LIVESTOCK">畜牧</Option>
                          <Option value="AQUACULTURE">水产养殖</Option>
                          <Option value="TEA">茶叶</Option>
                        </Select>
                      </Form.Item>
                    </Col>
                    <Col span={12}>
                      <Form.Item name="area" label="农场面积(亩)">
                        <InputNumber
                          placeholder="请输入面积"
                          style={{ width: '100%' }}
                          min={0}
                          precision={2}
                        />
                      </Form.Item>
                    </Col>
                  </Row>

                  <Row gutter={16}>
                    <Col span={8}>
                      <Form.Item name="province" label="省份">
                        <Select placeholder="请选择省份">
                          <Option value="广东省">广东省</Option>
                          <Option value="浙江省">浙江省</Option>
                          <Option value="江苏省">江苏省</Option>
                          <Option value="山东省">山东省</Option>
                          <Option value="四川省">四川省</Option>
                          <Option value="陕西省">陕西省</Option>
                          <Option value="福建省">福建省</Option>
                          <Option value="云南省">云南省</Option>
                        </Select>
                      </Form.Item>
                    </Col>
                    <Col span={8}>
                      <Form.Item name="city" label="城市">
                        <Input placeholder="请输入城市" />
                      </Form.Item>
                    </Col>
                    <Col span={8}>
                      <Form.Item name="certification" label="认证类型">
                        <Select placeholder="请选择认证类型">
                          <Option value="ORGANIC">有机认证</Option>
                          <Option value="GREEN">绿色认证</Option>
                          <Option value="GEA_FREE">无公害认证</Option>
                          <Option value="NONE">无认证</Option>
                        </Select>
                      </Form.Item>
                    </Col>
                  </Row>

                  <Row gutter={16}>
                    <Col span={12}>
                      <Form.Item name="certificationNo" label="认证编号">
                        <Input placeholder="请输入认证编号" />
                      </Form.Item>
                    </Col>
                    <Col span={12}>
                      <Form.Item name="certificationExpiry" label="认证有效期">
                        <Input type="date" placeholder="请选择有效期" />
                      </Form.Item>
                    </Col>
                  </Row>

                  <Form.Item name="address" label="详细地址">
                    <TextArea rows={2} placeholder="请输入详细地址" />
                  </Form.Item>

                  <Row gutter={16}>
                    <Col span={12}>
                      <Form.Item name="latitude" label="纬度">
                        <Input placeholder="如：34.34158" />
                      </Form.Item>
                    </Col>
                    <Col span={12}>
                      <Form.Item name="longitude" label="经度">
                        <Input placeholder="如：108.9398" />
                      </Form.Item>
                    </Col>
                  </Row>

                  <Form.Item name="description" label="农场描述">
                    <TextArea rows={4} placeholder="请输入农场描述" />
                  </Form.Item>

                  <Form.Item label="农场图片">
                    <Upload
                      listType="picture-card"
                      action="/upload"
                      maxCount={9}
                    >
                      <div>
                        <PlusOutlined />
                        <div style={{ marginTop: 8 }}>上传</div>
                      </div>
                    </Upload>
                  </Form.Item>

                  <Form.Item>
                    <Space>
                      <Button
                        type="primary"
                        htmlType="submit"
                        icon={<SaveOutlined />}
                        loading={updateMutation.isLoading}
                      >
                        保存
                      </Button>
                      <Button onClick={() => setIsEditing(false)}>取消</Button>
                    </Space>
                  </Form.Item>
                </Form>
              ) : (
                <Descriptions bordered column={2}>
                  <Descriptions.Item label="农场名称">
                    <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                      {farm.name}
                      {getStatusBadge(farm.status)}
                    </div>
                  </Descriptions.Item>
                  <Descriptions.Item label="农场类型">
                    {getFarmTypeLabel(farm.farmType)}
                  </Descriptions.Item>
                  <Descriptions.Item label="农场面积">
                    {farm.area} 亩
                  </Descriptions.Item>
                  <Descriptions.Item label="认证类型">
                    <Tag
                      color={farm.certification === 'ORGANIC' ? 'green' : farm.certification === 'GREEN' ? 'blue' : 'default'}
                    >
                      {getCertificationLabel(farm.certification)}
                    </Tag>
                  </Descriptions.Item>
                  <Descriptions.Item label="认证编号">
                    {farm.certificationNo || '-'}
                  </Descriptions.Item>
                  <Descriptions.Item label="认证有效期">
                    {farm.certificationExpiry || '-'}
                  </Descriptions.Item>
                  <Descriptions.Item label="所在地区" span={2}>
                    {farm.province} {farm.city}
                  </Descriptions.Item>
                  <Descriptions.Item label="详细地址" span={2}>
                    {farm.address || '-'}
                  </Descriptions.Item>
                  <Descriptions.Item label="经纬度" span={2}>
                    纬度：{farm.latitude || '-'}，经度：{farm.longitude || '-'}
                  </Descriptions.Item>
                  <Descriptions.Item label="农场描述" span={2}>
                    {farm.description || '暂无描述'}
                  </Descriptions.Item>
                  <Descriptions.Item label="创建时间">
                    {farm.createdAt}
                  </Descriptions.Item>
                  <Descriptions.Item label="更新时间">
                    {farm.updatedAt}
                  </Descriptions.Item>
                </Descriptions>
              )}
            </Card>
          </Col>

          <Col span={8}>
            <Card title="📸 农场图片">
              {farm.images && farm.images.length > 0 ? (
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: 8 }}>
                  {farm.images.slice(0, 4).map((img, index) => (
                    <img
                      key={index}
                      src={img}
                      alt={`farm-${index}`}
                      style={{ width: '100%', height: 100, objectFit: 'cover', borderRadius: 4 }}
                    />
                  ))}
                </div>
              ) : (
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: 8 }}>
                  {[1, 2, 3, 4].map((index) => (
                    <img
                      key={index}
                      src={`https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=organic%20farm%20green%20field%20nature%20scene%20${index}&image_size=square`}
                      alt={`farm-${index}`}
                      style={{ width: '100%', height: 100, objectFit: 'cover', borderRadius: 4 }}
                    />
                  ))}
                </div>
              )}
            </Card>

            <Card title="📊 运营概览" style={{ marginTop: 16 }}>
              <div style={{ textAlign: 'center' }}>
                <div style={{ fontSize: 32, fontWeight: 700, color: '#52c41a' }}>8</div>
                <div style={{ color: '#666', marginTop: 4 }}>在售产品</div>
              </div>
              <div style={{ marginTop: 16, textAlign: 'center' }}>
                <div style={{ fontSize: 32, fontWeight: 700, color: '#1890ff' }}>156</div>
                <div style={{ color: '#666', marginTop: 4 }}>本月订单</div>
              </div>
              <div style={{ marginTop: 16, textAlign: 'center' }}>
                <div style={{ fontSize: 32, fontWeight: 700, color: '#722ed1' }}>¥28,560</div>
                <div style={{ color: '#666', marginTop: 4 }}>本月销售额</div>
              </div>
            </Card>
          </Col>
        </Row>
      ) : (
        <Card>
          <div style={{ textAlign: 'center', padding: 48 }}>
            <p>您还没有注册农场</p>
            <Button type="primary" style={{ marginTop: 16 }}>
              注册农场
            </Button>
          </div>
        </Card>
      )}
    </div>
  )
}

export default FarmInfoPage
