<script setup>
/**
 * 管理后台概览 —— 文档 4.4。
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { adminStats } from '../../api/admin'
import { User, Shop, Goods, CircleCheck, Bell, List, Van, Warning } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const stats = ref({
  userTotal: 0, merchantTotal: 0, productTotal: 0, onlineTotal: 0,
  pendingAudit: 0, orderTotal: 0, shipping: 0, abnormal: 0
})

const cards = [
  { key: 'userTotal', label: '用户数', icon: User, color: '#409eff', to: 'platform' },
  { key: 'merchantTotal', label: '商家数', icon: Shop, color: '#2f80ed', to: 'platform' },
  { key: 'productTotal', label: '商品总数', icon: Goods, color: '#13c2c2', to: 'audit' },
  { key: 'onlineTotal', label: '在售商品', icon: CircleCheck, color: '#67c23a', to: 'audit' },
  { key: 'pendingAudit', label: '待审核', icon: Bell, color: '#e6a23c', to: 'audit' },
  { key: 'orderTotal', label: '订单总数', icon: List, color: '#909399', to: 'logistics' },
  { key: 'shipping', label: '运输中', icon: Van, color: '#2f80ed', to: 'logistics' },
  { key: 'abnormal', label: '异常物流', icon: Warning, color: '#f56c6c', to: 'logistics' }
]

async function load() {
  loading.value = true
  try {
    stats.value = await adminStats()
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)
</script>

<template>
  <div v-loading="loading" class="admin-dash">
    <el-alert
      v-if="stats.pendingAudit > 0"
      :title="`有 ${stats.pendingAudit} 件商品待审核，请及时处理的商品上架`"
      type="warning"
      :closable="false"
      show-icon
      class="alert"
    />
    <el-row :gutter="16">
      <el-col v-for="c in cards" :key="c.key" :span="6">
        <el-card shadow="hover" class="stat-card" @click="router.push('/admin/' + c.to)">
          <div class="stat-icon" :style="{ background: c.color }">
            <el-icon><component :is="c.icon" /></el-icon>
          </div>
          <div>
            <div class="stat-num">{{ stats[c.key] }}</div>
            <div class="stat-label">{{ c.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.alert {
  border-radius: 8px;
  margin-bottom: 16px;
}
.stat-card {
  border-radius: 10px;
  cursor: pointer;
  margin-bottom: 16px;
}
.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 14px;
}
.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
}
.stat-num {
  font-size: 26px;
  font-weight: 700;
}
.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
}
</style>
