import React, { useState } from 'react'
import {
  Card,
  Table,
  Tag,
  Button,
  Space,
  Modal,
  Descriptions,
  Image,
  message,
} from 'antd'
import { CheckCircleOutlined, CloseCircleOutlined, EyeOutlined } from '@ant-design/icons'
import { useQuery, useQueryClient } from 'react-query'
import { farmApi } from '../../services/api'

function AdminFarmAuditPage() {
  const [selectedFarm, setSelectedFarm] = useState(null)
  const [detailModalVisible, setDetailModalVisible] = useState(false)
  const queryClient = useQueryClient()

  const { data, isLoading, refetch } = useQuery(['farms', 'audit'], () =>
    farmApi.getList({ status: 'PENDING' })
  )

  const farms = data?.data?.records || []

  const handleApprove = (id) => {
    Modal.confirm({
      title: '审核通过',
      content: '确定要通过该农场的审核吗？',
      okText: '确认通过',
      okType: 'primary',
      cancelText: '取消',
      onOk: async () => {
        try {
          await farmApi.approve(id)
          message.success('审核通过')
          refetch()
          queryClient.invalidateQueries(['farms', 'audit'])
        } catch (error) {
          message.error(error.message || '操作失败')
        }
      },
    })
  }

  const handleReject = (id) => {
    Modal.confirm({
      title: '审核不通过',
      content: '确定要驳回该农场的审核吗？',
      okText: '确认驳回',
      okType: 'danger',
      cancelText: '取消',
      onOk: async () => {
        try {
          await farmApi.suspend(id)
          message.success('已驳回')
          refetch()
        } catch (error) {
          message.error(error.message || '操作失败')
        }
      },
    })
  }

  const handleViewDetail = (farm) => {
    setSelectedFarm(farm)
    setDetailModalVisible(true)
  }

  const getCertificationBadge = (cert) => {
    switch (cert) {
      case 'ORGANIC':
        return <Tag color="green">有机认证</Tag>
      case 'GREEN':
        return <Tag color="blue">绿色认证</Tag>
      case 'GEA_FREE':
        return <Tag color="cyan">无公害认证</Tag>
      default:
        return <Tag>无认证</Tag>
    }
  }

  const columns = [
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
      render: (type) => {
        const labels = {
          CROP: '粮食作物',
          FRUIT: '水果',
          VEGETABLE: '蔬菜',
          LIVESTOCK: '畜牧',
          AQUACULTURE: '水产养殖',
          TEA: '茶叶',
        }
        return labels[type] || type
      },
    },
    {
      title: '认证类型',
      dataIndex: 'certification',
      key: 'certification',
      render: (cert) => getCertificationBadge(cert),
    },
    {
      title: '农场面积',
      dataIndex: 'area',
      key: 'area',
      render: (area) => (area ? `${area} 亩` : '-'),
    },
    {
      title: '所在地区',
      key: 'location',
      render: (_, record) => (
        <div>
          <div>{record.province}</div>
          <div style={{ color: '#999', fontSize: 12 }}>{record.city}</div>
        </div>
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        switch (status) {
          case 'PENDING':
            return <Tag color="warning">待审核</Tag>
          case 'APPROVED':
            return <Tag color="success">已通过</Tag>
          case 'SUSPENDED':
            return <Tag color="error">已驳回</Tag>
          default:
            return <Tag>{status}</Tag>
        }
      },
    },
    {
      title: '操作',
      key: 'action',
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => handleViewDetail(record)}>
            详情
          </Button>
          {record.status === 'PENDING' && (
            <>
              <Button
                type="primary"
                size="small"
                icon={<CheckCircleOutlined />}
                onClick={() => handleApprove(record.id)}
              >
                通过
              </Button>
              <Button
                danger
                size="small"
                icon={<CloseCircleOutlined />}
                onClick={() => handleReject(record.id)}
              >
                驳回
              </Button>
            </>
          )}
        </Space>
      ),
    },
  ]

  return (
    <div>
      <div className="page-header">
        <h2 className="page-title">🏠 农场审核</h2>
        <p className="page-desc">审核农场资质和现场照片</p>
      </div>

      <Card>
        <Table
          columns={columns}
          dataSource={farms}
          rowKey="id"
          loading={isLoading}
          pagination={{
            pageSize: 10,
            showSizeChanger: true,
            showTotal: (total) => `共 ${total} 条记录`,
          }}
        />
      </Card>

      <Modal
        title="农场详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={
          selectedFarm?.status === 'PENDING' ? (
            <Space>
              <Button onClick={() => setDetailModalVisible(false)}>取消</Button>
              <Button
                danger
                icon={<CloseCircleOutlined />}
                onClick={() => {
                  handleReject(selectedFarm.id)
                  setDetailModalVisible(false)
                }}
              >
                驳回
              </Button>
              <Button
                type="primary"
                icon={<CheckCircleOutlined />}
                onClick={() => {
                  handleApprove(selectedFarm.id)
                  setDetailModalVisible(false)
                }}
              >
                通过
              </Button>
            </Space>
          ) : null
        }
        width={800}
      >
        {selectedFarm && (
          <div>
            <Descriptions bordered column={2} style={{ marginBottom: 16 }}>
              <Descriptions.Item label="农场名称" span={2}>
                {selectedFarm.name}
              </Descriptions.Item>
              <Descriptions.Item label="农场类型">
                {selectedFarm.farmType}
              </Descriptions.Item>
              <Descriptions.Item label="认证类型">
                {getCertificationBadge(selectedFarm.certification)}
              </Descriptions.Item>
              <Descriptions.Item label="认证编号">
                {selectedFarm.certificationNo || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="认证有效期">
                {selectedFarm.certificationExpiry || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="农场面积">
                {selectedFarm.area} 亩
              </Descriptions.Item>
              <Descriptions.Item label="状态">
                {selectedFarm.status === 'PENDING' ? (
                  <Tag color="warning">待审核</Tag>
                ) : selectedFarm.status === 'APPROVED' ? (
                  <Tag color="success">已通过</Tag>
                ) : (
                  <Tag color="error">已驳回</Tag>
                )}
              </Descriptions.Item>
              <Descriptions.Item label="所在地区" span={2}>
                {selectedFarm.province} {selectedFarm.city}
              </Descriptions.Item>
              <Descriptions.Item label="详细地址" span={2}>
                {selectedFarm.address || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="经纬度" span={2}>
                纬度：{selectedFarm.latitude || '-'}，经度：{selectedFarm.longitude || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="农场描述" span={2}>
                {selectedFarm.description || '暂无描述'}
              </Descriptions.Item>
            </Descriptions>

            {selectedFarm.images && selectedFarm.images.length > 0 && (
              <Card title="农场图片" size="small">
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 8 }}>
                  {selectedFarm.images.slice(0, 8).map((img, index) => (
                    <Image
                      key={index}
                      width="100%"
                      height={120}
                      src={img}
                      style={{ objectFit: 'cover', borderRadius: 4 }}
                    />
                  ))}
                </div>
              </Card>
            )}
          </div>
        )}
      </Modal>
    </div>
  )
}

export default AdminFarmAuditPage
