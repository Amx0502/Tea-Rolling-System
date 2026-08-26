<template>
  <div class="layout-wrapper">
    <aside class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="sidebar-header">
        <div class="brand">
          <img src="/icon/logo.png" class="brand-logo-img" />
          <div class="brand-text" v-show="!isCollapsed">
            <h3>永兴机械</h3>
            <p>茶揉智策系统</p>
          </div>
        </div>
      </div>

      <div class="toggle-btn" @click="toggleSidebar">
        <el-icon size="18" color="#fff">
          <component :is="isCollapsed ? 'Expand' : 'Fold'" />
        </el-icon>
      </div>

      <nav class="sidebar-nav">
        <div
          v-for="item in menuItems"
          :key="item.path"
          class="nav-item"
          :class="{ active: $route.path === item.path }"
          @click="$router.push(item.path)"
        >
          <el-icon size="18"><component :is="item.icon" /></el-icon>
          <span class="nav-title" v-show="!isCollapsed">{{ item.title }}</span>
          <span class="nav-sub" v-show="!isCollapsed">{{ item.sub }}</span>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div class="user-info">
          <el-avatar size="small" :icon="UserFilled" style="background: #4caf50;" />
          <div class="user-text" v-show="!isCollapsed">
            <p class="user-name">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</p>
            <p class="user-role">{{ userStore.userInfo?.role === 'ADMIN' ? '管理员' : '操作员' }}</p>
          </div>
        </div>
        <el-button type="danger" text size="small" @click="handleLogout" class="logout-btn">
          <el-icon><SwitchButton /></el-icon>
          <span v-show="!isCollapsed" style="margin-left:4px">退出</span>
        </el-button>
      </div>
    </aside>

    <main class="main-content" :class="{ collapsed: isCollapsed }">
      <header class="top-header">
        <div class="header-title">
          <h2>{{ pageTitle }}</h2>
          <p class="breadcrumb">茶揉智策工艺参数优化与追溯系统 / {{ pageTitle }}</p>
        </div>
        <div class="header-actions">
          <div class="time-display">{{ currentTime }}</div>
        </div>
      </header>
      <div class="page-content">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../store'
import { UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapsed = ref(false)

onMounted(() => {
  const saved = localStorage.getItem('sidebar-collapsed')
  if (saved !== null) {
    isCollapsed.value = saved === 'true'
  }
})

function toggleSidebar() {
  isCollapsed.value = !isCollapsed.value
  localStorage.setItem('sidebar-collapsed', isCollapsed.value)
}

const menuItems = [
  { path: '/dashboard', title: '系统首页', sub: 'Dashboard', icon: 'HomeFilled' },
  { path: '/category', title: '茶叶种类', sub: 'Tea Category', icon: 'Collection' },
  { path: '/equipment', title: '生产设备', sub: 'Equipment', icon: 'Monitor' },
  { path: '/origin', title: '产地信息', sub: 'Origin', icon: 'MapLocation' },
  { path: '/process-param', title: '工艺参数', sub: 'Parameters', icon: 'SetUp' },
  { path: '/query-recommend', title: '标准查询', sub: 'Query', icon: 'Search' },
  { path: '/optimize', title: '决策优化', sub: 'Optimize', icon: 'Cpu' },
  { path: '/process-record', title: '生产记录', sub: 'Records', icon: 'Document' }
]

const pageTitle = computed(() => {
  const item = menuItems.find(i => i.path === route.path)
  return item ? item.title : '茶揉智策工艺参数优化与追溯系统'
})

const currentTime = ref('')
let timer = null
onMounted(() => {
  const update = () => {
    const now = new Date()
    currentTime.value = now.toLocaleDateString('zh-CN') + ' ' + now.toLocaleTimeString('zh-CN')
  }
  update()
  timer = setInterval(update, 1000)
})
onBeforeUnmount(() => clearInterval(timer))

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout-wrapper {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: #f0f7ee;
}

/* 侧边栏 */
.sidebar {
  width: 240px;
  background: linear-gradient(180deg, #1b5e20 0%, #2e7d32 60%, #388e3c 100%);
  display: flex;
  flex-direction: column;
  position: relative;
  box-shadow: 4px 0 20px rgba(27,94,32,0.2);
  z-index: 10;
  transition: width 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
}
.sidebar.collapsed {
  width: 64px;
}

.sidebar::before {
  content: '';
  position: absolute;
  top: 0; right: 0; width: 100%; height: 100%;
  background: radial-gradient(circle at 80% 20%, rgba(255,255,255,0.08) 0%, transparent 50%);
  pointer-events: none;
}

/* 展开/收缩按钮 */
.toggle-btn {
  position: absolute;
  top: 80px;
  right: -12px;
  width: 24px; height: 24px;
  background: linear-gradient(135deg, #2e7d32, #4caf50);
  border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(46,125,50,0.4);
  z-index: 20;
  transition: transform 0.3s ease;
}
.toggle-btn:hover {
  transform: scale(1.1);
}
.sidebar.collapsed .toggle-btn {
  transform: rotate(180deg);
}
.sidebar.collapsed .toggle-btn:hover {
  transform: rotate(180deg) scale(1.1);
}

/* 头部品牌 */
.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255,255,255,0.15);
  position: relative;
  z-index: 1;
  transition: padding 0.35s ease;
}
.sidebar.collapsed .sidebar-header {
  padding: 24px 10px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  transition: gap 0.35s ease;
}
.sidebar.collapsed .brand {
  justify-content: center;
}
.brand-logo-img {
  width: 44px; height: 44px;
  object-fit: contain;
  background: rgba(255,255,255,0.2);
  border-radius: 12px;
  padding: 4px;
  backdrop-filter: blur(4px);
  border: 1px solid rgba(255,255,255,0.3);
  flex-shrink: 0;
}
.sidebar.collapsed .brand-logo-img {
  width: 36px; height: 36px;
  padding: 3px;
}
.brand-text h3 {
  font-size: 16px; color: white; font-weight: 600; letter-spacing: 1px;
  margin-bottom: 2px;
  white-space: nowrap;
  overflow: hidden;
}
.brand-text p {
  font-size: 11px; color: rgba(255,255,255,0.7); letter-spacing: 1px;
  white-space: nowrap;
  overflow: hidden;
}

/* 导航菜单 */
.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  overflow-y: auto;
  overflow-x: hidden;
  position: relative; z-index: 1;
  transition: padding 0.35s ease;
}
.sidebar.collapsed .sidebar-nav {
  padding: 16px 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  margin-bottom: 4px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: rgba(255,255,255,0.75);
  position: relative;
  white-space: nowrap;
}
.sidebar.collapsed .nav-item {
  justify-content: center;
  padding: 12px 0;
}
.nav-item:hover {
  background: rgba(255,255,255,0.12);
  color: white;
}
.nav-item.active {
  background: rgba(255,255,255,0.2);
  color: white;
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}
.nav-item.active::before {
  content: '';
  position: absolute; left: 0; top: 50%; transform: translateY(-50%);
  width: 3px; height: 20px; background: #fff; border-radius: 2px;
}
.nav-title { font-size: 14px; font-weight: 500; }
.nav-sub { font-size: 10px; opacity: 0.6; margin-left: auto; text-transform: uppercase; letter-spacing: 1px; }

/* 底部用户信息 */
.sidebar-footer {
  padding: 16px;
  border-top: 1px solid rgba(255,255,255,0.15);
  position: relative; z-index: 1;
  transition: padding 0.35s ease;
  display: flex;
  flex-direction: column;
  align-items: stretch;
}
.sidebar.collapsed .sidebar-footer {
  padding: 12px 0;
  align-items: center;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  transition: all 0.35s ease;
}
.sidebar.collapsed .user-info {
  justify-content: center;
  margin-bottom: 8px;
}
.user-text { flex: 1; overflow: hidden; }
.user-name { font-size: 13px; color: white; font-weight: 500; white-space: nowrap; }
.user-role { font-size: 11px; color: rgba(255,255,255,0.6); white-space: nowrap; }
.logout-btn {
  width: 100%; color: rgba(255,255,255,0.8) !important;
  background: rgba(255,255,255,0.1) !important; border-radius: 8px !important;
  transition: all 0.3s ease;
}
.sidebar.collapsed .logout-btn {
  width: 36px;
  height: 36px;
  padding: 0 !important;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto;
}
.logout-btn:hover { background: rgba(244,67,54,0.3) !important; color: white !important; }

/* 主内容区 */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: margin-left 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}

.top-header {
  height: 70px;
  background: rgba(255,255,255,0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid #e8f5e9;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  box-shadow: 0 2px 12px rgba(46,125,50,0.06);
  z-index: 5;
}
.header-title h2 {
  font-size: 18px; color: #1b5e20; font-weight: 600; letter-spacing: 1px;
}
.breadcrumb {
  font-size: 12px; color: #81c784; margin-top: 2px;
}
.time-display {
  background: linear-gradient(135deg, #e8f5e9, #f0f7ee);
  padding: 8px 16px; border-radius: 20px;
  font-size: 13px; color: #2e7d32; font-weight: 500;
  border: 1px solid #c8e6c9;
}

.page-content {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background: #f0f7ee;
  position: relative;
}
.page-content::before {
  content: '';
  position: fixed; top: 70px; right: 0; width: 400px; height: 400px;
  background: radial-gradient(circle, rgba(129,199,132,0.08) 0%, transparent 70%);
  pointer-events: none; z-index: 0;
}
</style>
