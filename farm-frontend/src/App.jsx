import React from 'react'
import { Routes, Route, Link, useLocation } from 'react-router-dom'
import { Layout, Menu, Button, Dropdown, Avatar, Badge } from 'antd'
import {
  HomeOutlined,
  SearchOutlined,
  ShoppingCartOutlined,
  UserOutlined,
  BarChartOutlined,
  ShopOutlined,
  FileTextOutlined,
  LogoutOutlined,
} from '@ant-design/icons'
import { useUserStore, useCartStore } from './store'

import HomePage from './pages/HomePage'
import TracePage from './pages/TracePage'
import ProductListPage from './pages/ProductListPage'
import ProductDetailPage from './pages/ProductDetailPage'
import OrderPage from './pages/OrderPage'
import CartPage from './pages/CartPage'
import CheckoutPage from './pages/CheckoutPage'

import FarmDashboardPage from './pages/farm/DashboardPage'
import FarmInfoPage from './pages/farm/FarmInfoPage'
import FarmProductPage from './pages/farm/ProductPage'
import FarmProductionPage from './pages/farm/ProductionPage'
import FarmQualityPage from './pages/farm/QualityPage'
import FarmTraceCodePage from './pages/farm/TraceCodePage'
import FarmOrderPage from './pages/farm/OrderPage'

import AdminDashboardPage from './pages/admin/DashboardPage'
import AdminFarmAuditPage from './pages/admin/FarmAuditPage'
import AdminProductAuditPage from './pages/admin/ProductAuditPage'
import AdminQualityAuditPage from './pages/admin/QualityAuditPage'
import AdminStatsPage from './pages/admin/StatsPage'

function Header({ role }) {
  const location = useLocation()
  const { user, logout } = useUserStore()
  const { getItemCount } = useCartStore()

  const customerMenu = [
    { key: '/', label: <Link to="/">首页</Link>, icon: <HomeOutlined /> },
    { key: '/products', label: <Link to="/products">产品商城</Link>, icon: <ShopOutlined /> },
    { key: '/trace', label: <Link to="/trace">溯源查询</Link>, icon: <SearchOutlined /> },
  ]

  const farmMenu = [
    { key: '/farm', label: <Link to="/farm">工作台</Link>, icon: <BarChartOutlined /> },
    { key: '/farm/products', label: <Link to="/farm/products">产品管理</Link>, icon: <ShopOutlined /> },
    { key: '/farm/orders', label: <Link to="/farm/orders">订单管理</Link>, icon: <FileTextOutlined /> },
    { key: '/farm/trace-codes', label: <Link to="/farm/trace-codes">溯源码管理</Link>, icon: <SearchOutlined /> },
  ]

  const adminMenu = [
    { key: '/admin', label: <Link to="/admin">工作台</Link>, icon: <BarChartOutlined /> },
    { key: '/admin/farms', label: <Link to="/admin/farms">农场审核</Link>, icon: <ShopOutlined /> },
    { key: '/admin/stats', label: <Link to="/admin/stats">数据统计</Link>, icon: <BarChartOutlined /> },
  ]

  const getMenuItems = () => {
    switch (role) {
      case 'farm':
        return farmMenu
      case 'admin':
        return adminMenu
      default:
        return customerMenu
    }
  }

  const userMenu = [
    {
      key: 'orders',
      label: <Link to="/orders">我的订单</Link>,
      icon: <FileTextOutlined />,
    },
    {
      key: 'logout',
      label: '退出登录',
      icon: <LogoutOutlined />,
      danger: true,
      onClick: logout,
    },
  ]

  return (
    <Layout.Header className="header">
      <h1 className="header-title">🌱 农产品产地溯源系统</h1>
      <div style={{ display: 'flex', alignItems: 'center', gap: 24 }}>
        <Menu
          mode="horizontal"
          selectedKeys={[location.pathname]}
          items={getMenuItems()}
          style={{ background: 'transparent', border: 'none' }}
        />
        {role === 'customer' && (
          <Link to="/cart" style={{ color: '#fff' }}>
            <Badge count={getItemCount()}>
              <ShoppingCartOutlined style={{ fontSize: 20 }} />
            </Badge>
          </Link>
        )}
        <Dropdown menu={{ items: userMenu }} placement="bottomRight">
          <div style={{ display: 'flex', alignItems: 'center', cursor: 'pointer', color: '#fff' }}>
            <Avatar icon={<UserOutlined />} size="small" style={{ marginRight: 8 }} />
            <span>{user?.name || '用户'}</span>
          </div>
        </Dropdown>
      </div>
    </Layout.Header>
  )
}

function CustomerLayout() {
  return (
    <Layout className="layout">
      <Header role="customer" />
      <Layout.Content className="content">
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/trace" element={<TracePage />} />
          <Route path="/products" element={<ProductListPage />} />
          <Route path="/products/:id" element={<ProductDetailPage />} />
          <Route path="/cart" element={<CartPage />} />
          <Route path="/checkout" element={<CheckoutPage />} />
          <Route path="/orders" element={<OrderPage />} />
          <Route path="/orders/:id" element={<OrderPage />} />
        </Routes>
      </Layout.Content>
      <Layout.Footer className="footer">
        © 2024 农产品产地溯源系统 - 让每一份食材都可追溯
      </Layout.Footer>
    </Layout>
  )
}

function FarmLayout() {
  const location = useLocation()

  const menuItems = [
    { key: '/farm', label: '工作台', icon: <BarChartOutlined /> },
    { key: '/farm/info', label: '农场信息', icon: <ShopOutlined /> },
    { key: '/farm/products', label: '产品管理', icon: <ShopOutlined /> },
    { key: '/farm/production', label: '生产记录', icon: <FileTextOutlined /> },
    { key: '/farm/quality', label: '质检管理', icon: <FileTextOutlined /> },
    { key: '/farm/trace-codes', label: '溯源码管理', icon: <SearchOutlined /> },
    { key: '/farm/orders', label: '订单管理', icon: <FileTextOutlined /> },
  ]

  return (
    <Layout className="layout">
      <Header role="farm" />
      <Layout>
        <Layout.Sider width={200} style={{ background: '#fff' }}>
          <Menu
            mode="inline"
            selectedKeys={[location.pathname]}
            items={menuItems}
            style={{ height: '100%', borderRight: 0 }}
          />
        </Layout.Sider>
        <Layout.Content className="content">
          <Routes>
            <Route path="/" element={<FarmDashboardPage />} />
            <Route path="/info" element={<FarmInfoPage />} />
            <Route path="/products" element={<FarmProductPage />} />
            <Route path="/production" element={<FarmProductionPage />} />
            <Route path="/quality" element={<FarmQualityPage />} />
            <Route path="/trace-codes" element={<FarmTraceCodePage />} />
            <Route path="/orders" element={<FarmOrderPage />} />
          </Routes>
        </Layout.Content>
      </Layout>
    </Layout>
  )
}

function AdminLayout() {
  const location = useLocation()

  const menuItems = [
    { key: '/admin', label: '工作台', icon: <BarChartOutlined /> },
    { key: '/admin/farms', label: '农场审核', icon: <ShopOutlined /> },
    { key: '/admin/products', label: '产品审核', icon: <ShopOutlined /> },
    { key: '/admin/quality', label: '质检抽检', icon: <FileTextOutlined /> },
    { key: '/admin/stats', label: '数据统计', icon: <BarChartOutlined /> },
  ]

  return (
    <Layout className="layout">
      <Header role="admin" />
      <Layout>
        <Layout.Sider width={200} style={{ background: '#fff' }}>
          <Menu
            mode="inline"
            selectedKeys={[location.pathname]}
            items={menuItems}
            style={{ height: '100%', borderRight: 0 }}
          />
        </Layout.Sider>
        <Layout.Content className="content">
          <Routes>
            <Route path="/" element={<AdminDashboardPage />} />
            <Route path="/farms" element={<AdminFarmAuditPage />} />
            <Route path="/products" element={<AdminProductAuditPage />} />
            <Route path="/quality" element={<AdminQualityAuditPage />} />
            <Route path="/stats" element={<AdminStatsPage />} />
          </Routes>
        </Layout.Content>
      </Layout>
    </Layout>
  )
}

function App() {
  return (
    <Routes>
      <Route path="/farm/*" element={<FarmLayout />} />
      <Route path="/admin/*" element={<AdminLayout />} />
      <Route path="/*" element={<CustomerLayout />} />
    </Routes>
  )
}

export default App
