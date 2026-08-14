<script setup>
/**
 * 客服端布局 —— 顶栏（文档 4.5）。会话列表与聊天区由 WorkbenchView 承载。
 * 视觉对齐「集市优选」：浅色顶栏 + 蓝色标识。
 */
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ArrowDown, User, Service, SwitchButton } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const store = useStore()

const supportName = computed(() => store.getters['auth/displayName'])

function handleCommand(cmd) {
  if (cmd === 'logout') {
    store.dispatch('auth/logout')
    ElMessage.success('已退出登录')
    router.push('/support/login')
  }
}
</script>

<template>
  <div class="support-layout">
    <header class="topbar">
      <div class="left">
        <span class="logo-box"><el-icon><Service /></el-icon></span>
        <span class="title">优品商城 · 客服工作台</span>
        <span class="scope-tip">仅受理商品相关问题</span>
      </div>
      <div class="right">
        <el-dropdown trigger="click" @command="handleCommand">
          <span class="user-entry">
            <el-icon><User /></el-icon>
            <span class="uname">{{ supportName }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item :icon="SwitchButton" command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>
    <main class="content">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.support-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
}
.topbar {
  height: 60px;
  background: #fff;
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}
.left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.logo-box {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: var(--brand-light);
  color: var(--brand);
}
.logo-box .el-icon {
  font-size: 20px;
}
.title {
  font-size: 17px;
  font-weight: 800;
  color: #0f172a;
}
.scope-tip {
  font-size: 12px;
  background: var(--brand-light);
  color: var(--brand);
  padding: 3px 10px;
  border-radius: 999px;
  font-weight: 600;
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
  overflow: hidden;
  background: var(--bg);
}
</style>
