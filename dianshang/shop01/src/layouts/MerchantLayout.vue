<script setup>
/**
 * 商家端布局 —— 侧边栏 + 顶栏（含「订单未处理」红点提示，文档 4.2.5）。
 * 视觉对齐「集市优选」：浅色侧边栏 + 蓝色激活态。
 */
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useStore } from 'vuex'
import {
  DataBoard, Setting, Goods, List, ArrowDown, User, Fold, Expand, Bell
} from '@element-plus/icons-vue'
import { merchantStats } from '../api/merchant'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const store = useStore()

const collapsed = computed(() => store.state.app.sidebarCollapsed)
const shopName = computed(() => store.getters['auth/displayName'])
const pendingCount = ref(0)

const menus = [
  { index: '/merchant/dashboard', title: '工作台', icon: DataBoard },
  { index: '/merchant/shop', title: '店铺设置', icon: Setting },
  { index: '/merchant/products', title: '商品管理', icon: Goods },
  { index: '/merchant/orders', title: '订单管理', icon: List, badge: true }
]

const activeMenu = computed(() => route.path)

onMounted(async () => {
  try {
    const stats = await merchantStats()
    pendingCount.value = stats.pendingShip
  } catch (e) {
    pendingCount.value = 0
  }
})

function selectMenu(index) {
  router.push(index)
}
function handleCommand(cmd) {
  if (cmd === 'logout') {
    store.dispatch('auth/logout')
    ElMessage.success('已退出登录')
    router.push('/login')
  } else if (cmd === 'store') {
    router.push('/user')
  }
}
function toggle() {
  store.commit('app/TOGGLE_SIDEBAR')
}
</script>

<template>
  <div class="layout">
    <aside class="sidebar" :class="{ collapsed }">
      <div class="brand">
        <el-icon class="brand-icon"><Goods /></el-icon>
        <span v-show="!collapsed" class="brand-text">商家工作台</span>
      </div>
      <el-menu :default-active="activeMenu" class="menu" @select="selectMenu">
        <el-menu-item v-for="m in menus" :key="m.index" :index="m.index">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.title }}</span>
          <span v-if="m.badge && pendingCount > 0" class="red-dot">{{ pendingCount }}</span>
        </el-menu-item>
      </el-menu>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="left">
          <el-icon class="toggle" @click="toggle">
            <Fold v-if="!collapsed" /><Expand v-else />
          </el-icon>
          <span class="page-title">{{ route.meta.title }}</span>
        </div>
        <div class="right">
          <el-badge :value="pendingCount" :hidden="pendingCount === 0" :max="99">
            <el-icon class="bell"><Bell /></el-icon>
          </el-badge>
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-entry">
              <el-icon><User /></el-icon>
              <span class="uname">{{ shopName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="store">前往商城</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}
.sidebar {
  width: 224px;
  background: #fff;
  border-right: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  transition: width 0.25s;
}
.sidebar.collapsed {
  width: 64px;
}
.brand {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 18px;
  font-size: 17px;
  font-weight: 800;
  color: #0f172a;
  border-bottom: 1px solid var(--border);
}
.brand-icon {
  font-size: 24px;
  color: var(--brand);
}
.menu {
  border-right: none;
  background: transparent;
  flex: 1;
  padding-top: 8px;
}
.menu :deep(.el-menu-item) {
  color: #475569;
  border-radius: 10px;
  margin: 4px 10px;
  height: 46px;
}
.menu :deep(.el-menu-item.is-active) {
  background: var(--brand-light);
  color: var(--brand);
  font-weight: 600;
}
.menu :deep(.el-menu-item:hover) {
  background: #f1f5f9;
}
.red-dot {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  background: #ef4444;
  color: #fff;
  font-size: 11px;
  min-width: 16px;
  height: 16px;
  line-height: 16px;
  text-align: center;
  border-radius: 8px;
  padding: 0 4px;
}
.main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.topbar {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}
.left {
  display: flex;
  align-items: center;
  gap: 14px;
}
.toggle {
  font-size: 20px;
  cursor: pointer;
  color: #64748b;
}
.page-title {
  font-size: 17px;
  font-weight: 700;
  color: #0f172a;
}
.right {
  display: flex;
  align-items: center;
  gap: 18px;
}
.bell {
  font-size: 20px;
  color: #64748b;
  cursor: pointer;
}
.user-entry {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: var(--text);
}
.content {
  flex: 1;
  overflow-y: auto;
  background: var(--bg);
  padding: 20px;
}
</style>
