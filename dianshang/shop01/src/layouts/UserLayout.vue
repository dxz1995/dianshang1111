<script setup>
/**
 * 用户端布局 —— 顶部导航（Logo / 导航 / 搜索 / 购物车 / 用户菜单）+ 分类导航 + 页脚。
 * 视觉对齐「集市优选」原型：sticky 半透明顶栏、蓝色 Logo、浅色卡片风格。
 */
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useStore } from 'vuex'
import { Search, Shop, ShoppingCart, User, ArrowDown, List, Headset, Bell } from '@element-plus/icons-vue'
import { getCategories } from '../api/product'
import { getUnreadCount } from '../api/message'
import AppFooter from '../components/AppFooter.vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const store = useStore()

const keyword = ref('')
const categories = ref([])
const unreadMsgCount = ref(0)
let msgPollTimer = null

const displayName = computed(() => store.getters['auth/displayName'] || '未登录')
const cartCount = computed(() => store.getters['cart/count'])
const isLogin = computed(() => !!store.state.auth.token)

async function pollUnread() {
  if (!store.state.auth.token) return
  try {
    unreadMsgCount.value = await getUnreadCount()
  } catch (e) { /* ignore */ }
}

onMounted(async () => {
  try {
    categories.value = await getCategories()
  } catch (e) {
    categories.value = []
  }
  pollUnread()
  msgPollTimer = setInterval(pollUnread, 10000)
})
onBeforeUnmount(() => {
  if (msgPollTimer) clearInterval(msgPollTimer)
})

function doSearch() {
  router.push({ path: '/user/search', query: { keyword: keyword.value } })
}
function goCategory(id) {
  router.push({ path: '/user', query: id ? { categoryId: id } : {} })
}
function goHome() {
  router.push('/user')
}
function handleCommand(cmd) {
  if (cmd === 'orders') router.push('/user/orders')
  else if (cmd === 'address') router.push('/user/address')
  else if (cmd === 'messages') router.push('/user/messages')
  else if (cmd === 'logout') {
    store.dispatch('auth/logout')
    ElMessage.success('已退出登录')
    router.push('/login')
  } else if (cmd === 'merchant') {
    router.push('/merchant')
  }
}
</script>

<template>
  <div class="user-layout">
    <header class="topbar">
      <div class="topbar-inner">
        <button class="logo" @click="goHome" aria-label="返回商城首页">
          <span class="logo-box"><el-icon><Shop /></el-icon></span>
          <span class="logo-text">优品商城</span>
        </button>

        <nav class="nav">
          <span :class="{ active: route.path === '/user' }" @click="goHome">首页</span>
          <span :class="{ active: route.path === '/user/search' }" @click="router.push('/user/search')">商品分类</span>
          <span :class="{ active: route.path === '/user/orders' }" @click="router.push('/user/orders')">我的订单</span>
        </nav>

        <div class="search-box">
          <el-icon class="s-icon"><Search /></el-icon>
          <input
            v-model="keyword"
            class="s-input"
            placeholder="搜索商品名称、店铺或标签"
            @keyup.enter="doSearch"
          />
          <button class="s-btn" @click="doSearch">搜索</button>
        </div>

        <div class="actions">
          <el-badge :value="cartCount" :hidden="cartCount === 0" class="cart-badge">
            <button class="icon-btn" aria-label="购物车" @click="router.push('/user/cart')">
              <el-icon><ShoppingCart /></el-icon>
            </button>
          </el-badge>

          <template v-if="isLogin">
            <el-badge :value="unreadMsgCount" :hidden="unreadMsgCount === 0" class="cart-badge">
              <button class="icon-btn" aria-label="消息中心" @click="router.push('/user/messages')">
                <el-icon><Bell /></el-icon>
              </button>
            </el-badge>
            <el-dropdown trigger="click" @command="handleCommand">
              <span class="user-entry">
                <span class="avatar">{{ (displayName || '客').slice(0, 1) }}</span>
                <span class="uname">{{ displayName }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="messages" :icon="Bell">消息中心</el-dropdown-item>
                  <el-dropdown-item command="orders" :icon="List">我的订单</el-dropdown-item>
                  <el-dropdown-item command="address">收货地址</el-dropdown-item>
                  <el-dropdown-item command="merchant">商家中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <el-button v-else type="primary" class="login-btn" @click="router.push('/login')">
            注册 / 登录
          </el-button>
        </div>
      </div>

      <nav class="cat-nav">
        <span class="cat-item" :class="{ active: !route.query.categoryId }" @click="goCategory()">全部</span>
        <span
          v-for="c in categories"
          :key="c.id"
          class="cat-item"
          :class="{ active: String(route.query.categoryId) === String(c.id) }"
          @click="goCategory(c.id)"
        >{{ c.name }}</span>
      </nav>
    </header>

    <main class="content">
      <router-view />
    </main>

    <AppFooter />
  </div>
</template>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg);
}
.topbar {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: saturate(180%) blur(10px);
  border-bottom: 1px solid var(--border);
  position: sticky;
  top: 0;
  z-index: 100;
}
.topbar-inner {
  max-width: 1240px;
  margin: 0 auto;
  height: 72px;
  display: flex;
  align-items: center;
  gap: 28px;
  padding: 0 20px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
  background: none;
  border: none;
  padding: 0;
}
.logo-box {
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: var(--brand);
  color: #fff;
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.35);
}
.logo-box .el-icon {
  font-size: 22px;
}
.logo-text {
  font-size: 20px;
  font-weight: 800;
  color: #0f172a;
  letter-spacing: -0.01em;
}
.nav {
  display: flex;
  align-items: center;
  gap: 24px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
}
.nav span {
  cursor: pointer;
  transition: color 0.2s;
}
.nav span:hover,
.nav span.active {
  color: var(--brand);
}
.search-box {
  flex: 1;
  max-width: 480px;
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 0 6px 0 14px;
  height: 42px;
  transition: border-color 0.2s, box-shadow 0.2s;
}
.search-box:focus-within {
  border-color: var(--brand);
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.12);
}
.s-icon {
  color: #94a3b8;
  font-size: 18px;
}
.s-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 14px;
  background: transparent;
  color: var(--text);
}
.s-btn {
  border: none;
  background: var(--brand);
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  padding: 8px 18px;
  border-radius: 9px;
  cursor: pointer;
  transition: background 0.2s;
}
.s-btn:hover {
  background: var(--brand-2);
}
.actions {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-shrink: 0;
}
.icon-btn {
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  border-radius: 10px;
  border: none;
  background: transparent;
  color: #475569;
  cursor: pointer;
  transition: background 0.2s, color 0.2s;
}
.icon-btn:hover {
  background: #f1f5f9;
  color: var(--brand);
}
.icon-btn .el-icon {
  font-size: 21px;
}
.cart-badge :deep(.el-badge__content) {
  border: none;
}
.user-entry {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: var(--text);
  font-size: 14px;
}
.avatar {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border-radius: 999px;
  background: #fde68a;
  color: #78350f;
  font-size: 12px;
  font-weight: 700;
}
.uname {
  max-width: 80px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.login-btn {
  border-radius: 10px;
}
.cat-nav {
  max-width: 1240px;
  margin: 0 auto;
  display: flex;
  gap: 8px;
  padding: 0 20px 10px;
  flex-wrap: wrap;
}
.cat-item {
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  padding: 5px 14px;
  border-radius: 999px;
  transition: all 0.2s;
}
.cat-item:hover {
  color: var(--brand);
  background: var(--brand-light);
}
.cat-item.active {
  color: #fff;
  background: var(--brand);
}
.content {
  flex: 1;
  width: 100%;
}
@media (max-width: 768px) {
  .nav {
    display: none;
  }
  .topbar-inner {
    gap: 14px;
  }
}
</style>
