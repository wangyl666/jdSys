<template>
  <a-layout class="layout">
    <a-layout-sider
      v-model:collapsed="collapsed"
      :trigger="null"
      collapsible
      breakpoint="lg"
      class="sider"
    >
      <div class="logo">
        <template v-if="!collapsed">
          <home-outlined class="logo-icon" />
          <span class="logo-text">酒店管理系统</span>
        </template>
        <template v-else>
          <home-outlined class="logo-icon" />
        </template>
      </div>
      <a-menu
        v-model:selectedKeys="selectedKeys"
        theme="dark"
        mode="inline"
        :collapsed="collapsed"
        @click="handleMenuClick"
      >
        <a-menu-item key="/dashboard">
          <template #icon>
            <dashboard-outlined />
          </template>
          <span>首页</span>
        </a-menu-item>
        <a-menu-item key="/room-types">
          <template #icon>
            <profile-outlined />
          </template>
          <span>房型管理</span>
        </a-menu-item>
        <a-menu-item key="/rooms">
          <template #icon>
            <home-outlined />
          </template>
          <span>房间管理</span>
        </a-menu-item>
        <a-menu-item key="/check-in">
          <template #icon>
            <file-text-outlined />
          </template>
          <span>订单管理</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header class="header">
        <div class="header-left">
          <a-button
            type="text"
            class="menu-toggle-btn"
            @click="collapsed = !collapsed"
          >
            <menu-unfold-outlined v-if="collapsed" />
            <menu-fold-outlined v-else />
          </a-button>
          <a-breadcrumb class="breadcrumb">
            <a-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.name }}
            </a-breadcrumb-item>
          </a-breadcrumb>
        </div>
        <div class="header-right">
          <a-dropdown>
            <a class="user-info">
              <a-avatar :size="32">
                <template #icon>
                  <user-outlined />
                </template>
              </a-avatar>
              <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
              <down-outlined />
            </a>
            <template #overlay>
              <a-menu>
                <a-menu-item key="user-info" disabled>
                  <user-outlined />
                  <span>角色: {{ userStore.userInfo?.role === 'ADMIN' ? '管理员' : '员工' }}</span>
                </a-menu-item>
                <a-menu-divider />
                <a-menu-item key="logout" @click="handleLogout">
                  <logout-outlined />
                  <span>退出登录</span>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>
      <a-layout-content class="content">
        <router-view />
      </a-layout-content>
      <a-layout-footer class="footer">
        酒店管理系统 ©2024 Created with Vue3 + Spring Boot
      </a-layout-footer>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message, Modal } from 'ant-design-vue'
import {
  DashboardOutlined,
  ProfileOutlined,
  HomeOutlined,
  LoginOutlined,
  UserOutlined,
  LogoutOutlined,
  DownOutlined,
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  FileTextOutlined
} from '@ant-design/icons-vue'
import { logout } from '@/api/auth'
import { useUserStore } from '@/store/user'
import type { MenuInfo } from 'ant-design-vue/es/menu/interface'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const collapsed = ref(false)
const selectedKeys = ref<string[]>([])

const breadcrumbs = computed(() => {
  const matched = route.matched.filter(item => item.meta && item.meta.title)
  return matched.map(item => ({
    path: item.path,
    name: item.meta?.title as string
  }))
})

const handleMenuClick = ({ key }: MenuInfo) => {
  router.push(key)
}

const handleLogout = () => {
  Modal.confirm({
    title: '确认退出',
    content: '确定要退出登录吗？',
    okText: '确定',
    cancelText: '取消',
    async onOk() {
      try {
        await logout()
        userStore.logout()
        message.success('已退出登录')
        router.push('/login')
      } catch (error) {
        console.error('退出失败:', error)
      }
    }
  })
}

onMounted(() => {
  selectedKeys.value = [route.path]
})
</script>

<style scoped>
.layout {
  min-height: 100vh;
  height: 100vh;
  overflow: hidden;
}

.sider {
  overflow: auto;
  height: 100vh;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  background: rgba(255, 255, 255, 0.1);
}

.logo-icon {
  font-size: 24px;
  color: #1890ff;
}

.logo-text {
  margin-left: 12px;
  font-size: 16px;
  font-weight: bold;
  color: #fff;
  white-space: nowrap;
}

.header {
  padding: 0 24px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  position: sticky;
  top: 0;
  z-index: 10;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.breadcrumb {
  margin: 0;
}

.menu-toggle-btn {
  font-size: 18px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background 0.3s;
}

.user-info:hover {
  background: #f0f0f0;
}

.username {
  margin: 0 8px;
}

.content {
  margin: 24px;
  padding: 24px;
  background: #fff;
  min-height: 280px;
  border-radius: 8px;
  overflow: auto;
  flex: 1;
}

.footer {
  text-align: center;
  color: #999;
  flex-shrink: 0;
}

:deep(.ant-layout) {
  background: #f0f2f5;
  height: 100%;
  display: flex;
  flex-direction: column;
}

:deep(.ant-layout-sider) {
  background: #001529;
}

:deep(.ant-menu-dark) {
  background: #001529;
}

:deep(.ant-menu-dark .ant-menu-item-selected) {
  background: #1890ff;
}
</style>
