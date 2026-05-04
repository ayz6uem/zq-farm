import React, { useState } from 'react'
import {
  Card,
  Input,
  Button,
  Result,
  Descriptions,
  Timeline,
  Tag,
  Table,
  Space,
  Divider,
  Empty,
  Spin,
  message,
} from 'antd'
import {
  SearchOutlined,
  EnvironmentOutlined,
  UserOutlined,
  CalendarOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
} from '@ant-design/icons'
import { useQuery } from 'react-query'
import { traceApi } from '../services/api'

function TracePage() {
  const [traceCode, setTraceCode] = useState('')
  const [searchedCode, setSearchedCode] = useState('')
  const [isSearching, setIsSearching] = useState(false)

  const {
    data: traceInfo,
    isLoading,
    error,
    refetch,
  } = useQuery(
    ['trace', searchedCode],
    () => traceApi.getInfo(searchedCode),
    {
      enabled: !!searchedCode,
      retry: false,
    }
  )

  const { data: timeline } = useQuery(
    ['timeline', searchedCode],
    () => traceApi.getTimeline(searchedCode),
    {
      enabled: !!searchedCode && traceInfo,
    }
  )

  const handleSearch = () => {
    if (!traceCode.trim()) {
      message.warning('请输入溯源码')
      return
    }
    setSearchedCode(traceCode.trim())
    setIsSearching(true)
  }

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

  const getQualityBadge = (result) => {
    if (result === 'PASSED') {
      return (
        <Tag icon={<CheckCircleOutlined />} color="success">
          合格
        </Tag>
      )
    }
    return (
      <Tag icon={<CloseCircleOutlined />} color="error">
        不合格
      </Tag>
    )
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
      render: (result) => getQualityBadge(result),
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

  return (
    <div>
      <Card>
        <div style={{ textAlign: 'center', marginBottom: 32 }}>
          <h2 style={{ marginBottom: 8 }}>🔍 产品溯源查询</h2>
          <p style={{ color: '#666', marginBottom: 24 }}>
            扫描产品包装上的二维码，或输入溯源码，即可查询产品的完整溯源信息
          </p>
          <div className="search-box">
            <Input
              size="large"
              placeholder="请输入溯源码，如：TRACE20240101ABC001"
              value={traceCode}
              onChange={(e) => setTraceCode(e.target.value)}
              onPressEnter={handleSearch}
              prefix={<SearchOutlined style={{ color: '#999' }} />}
              style={{ flex: 1 }}
            />
            <Button
              type="primary"
              size="large"
              icon={<SearchOutlined />}
              onClick={handleSearch}
              loading={isLoading}
            >
              查询
            </Button>
          </div>
        </div>
      </Card>

      {isSearching && (
        <div style={{ marginTop: 24 }}>
          {isLoading ? (
            <Card>
              <div style={{ textAlign: 'center', padding: '48px' }}>
                <Spin size="large" />
                <p style={{ marginTop: 16 }}>正在查询溯源信息...</p>
              </div>
            </Card>
          ) : error ? (
            <Card>
              <Result
                status="error"
                title="查询失败"
                subTitle="未找到该溯源码对应的产品信息，请检查溯源码是否正确"
                extra={
                  <Button type="primary" onClick={() => setSearchedCode('')}>
                    重新查询
                  </Button>
                }
              />
            </Card>
          ) : traceInfo ? (
            <div className="trace-result">
              <Card title="📍 产品基础信息">
                <Descriptions bordered column={2}>
                  <Descriptions.Item label="产品名称">
                    {traceInfo.data?.product?.name}
                  </Descriptions.Item>
                  <Descriptions.Item label="产品分类">
                    {traceInfo.data?.product?.category}
                  </Descriptions.Item>
                  <Descriptions.Item label="品种">
                    {traceInfo.data?.product?.variety}
                  </Descriptions.Item>
                  <Descriptions.Item label="单位">
                    {traceInfo.data?.product?.unit}
                  </Descriptions.Item>
                  <Descriptions.Item label="产地">
                    {traceInfo.data?.product?.origin}
                  </Descriptions.Item>
                  <Descriptions.Item label="溯源码">
                    <Tag color="blue">{traceInfo.data?.traceCode}</Tag>
                  </Descriptions.Item>
                  <Descriptions.Item label="批次号">
                    {traceInfo.data?.batchNo}
                  </Descriptions.Item>
                  <Descriptions.Item label="生成时间">
                    {traceInfo.data?.createdAt}
                  </Descriptions.Item>
                </Descriptions>
              </Card>

              <Card title="🏠 农场信息" style={{ marginTop: 16 }}>
                <Descriptions bordered column={2}>
                  <Descriptions.Item label="农场名称">
                    {traceInfo.data?.farm?.name}
                  </Descriptions.Item>
                  <Descriptions.Item label="农场类型">
                    {traceInfo.data?.farm?.farmType}
                  </Descriptions.Item>
                  <Descriptions.Item label="认证类型">
                    {traceInfo.data?.farm?.certification === 'ORGANIC' ? (
                      <Tag color="green">有机认证</Tag>
                    ) : traceInfo.data?.farm?.certification === 'GREEN' ? (
                      <Tag color="blue">绿色认证</Tag>
                    ) : (
                      '无认证'
                    )}
                  </Descriptions.Item>
                  <Descriptions.Item label="认证编号">
                    {traceInfo.data?.farm?.certificationNo || '-'}
                  </Descriptions.Item>
                  <Descriptions.Item label="农场地址">
                    <Space>
                      <EnvironmentOutlined />
                      {traceInfo.data?.farm?.province} {traceInfo.data?.farm?.city}
                    </Space>
                  </Descriptions.Item>
                  <Descriptions.Item label="农场状态">
                    {traceInfo.data?.farm?.status === 'APPROVED' ? (
                      <Tag color="success">已审核通过</Tag>
                    ) : (
                      <Tag color="warning">待审核</Tag>
                    )}
                  </Descriptions.Item>
                </Descriptions>
              </Card>

              <Card title="📅 生产过程时间线" style={{ marginTop: 16 }}>
                {traceInfo.data?.productionRecords &&
                traceInfo.data.productionRecords.length > 0 ? (
                  <Timeline mode="left">
                    {[...traceInfo.data.productionRecords]
                      .sort(
                        (a, b) => new Date(b.recordDate) - new Date(a.recordDate)
                      )
                      .map((record, index) => (
                        <Timeline.Item
                          key={record.id || index}
                          color={stageColors[record.stage] || 'blue'}
                          label={record.recordDate}
                        >
                          <div className="timeline-stage">
                            <Tag color={stageColors[record.stage] || 'blue'}>
                              {stageLabels[record.stage] || record.stage}
                            </Tag>
                          </div>
                          <div className="timeline-desc">{record.description}</div>
                          {record.operatorName && (
                            <div style={{ marginTop: 4, fontSize: 12, color: '#999' }}>
                              <UserOutlined /> 操作人：{record.operatorName}
                            </div>
                          )}
                          {record.weather && (
                            <div style={{ fontSize: 12, color: '#999' }}>
                              <CalendarOutlined /> 天气：{record.weather}
                            </div>
                          )}
                        </Timeline.Item>
                      ))}
                  </Timeline>
                ) : (
                  <Empty description="暂无生产记录" />
                )}
              </Card>

              <Card title="📋 质检报告" style={{ marginTop: 16 }}>
                {traceInfo.data?.qualityTests &&
                traceInfo.data.qualityTests.length > 0 ? (
                  <Table
                    dataSource={traceInfo.data.qualityTests}
                    columns={qualityColumns}
                    rowKey="id"
                    pagination={false}
                    expandable={{
                      expandedRowRender: (record) => (
                        <div>
                          <p>
                            <strong>检测项目：</strong>
                          </p>
                          <pre
                            style={{
                              background: '#f5f5f5',
                              padding: 12,
                              borderRadius: 4,
                              whiteSpace: 'pre-wrap',
                            }}
                          >
                            {JSON.stringify(
                              JSON.parse(record.testItems || '{}'),
                              null,
                              2
                            )}
                          </pre>
                        </div>
                      ),
                    }}
                  />
                ) : (
                  <Empty description="暂无质检报告" />
                )}
              </Card>
            </div>
          ) : null}
        </div>
      )}
    </div>
  )
}

export default TracePage
