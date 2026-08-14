<script setup>
/**
 * 商家工作台 —— 文档 4.2。
 * 核心指标 + 「订单未处理」提示（与侧边栏红点联动）。
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { merchantStats } from '../../api/merchant'
import { Goods, SoldOut, Bell, List, Van, CircleCheck } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const stats = ref({
  productTotal: 0, onlineTotal: 0, pendingAudit: 0,
  orderTotal: 0, pendingShip: 0, shipped: 0, signed: 0
})

const cards = [
  { key: 'productTotal', label: '商品总数', icon: Goods, color: '#409eff' },
  { key: 'onlineTotal', label: '在售商品', icon: CircleCheck, color: '#67c23a' },
  { key: 'pendingAudit', label: '待审核', icon: Bell, color: '#e6a23c' },
  { key: 'orderTotal', label: '订单总数', icon: List, color: '#909399' },
  { key: 'pendingShip', label: '待发货', icon: SoldOut, color: '#f56c6c' },
  { key: 'shipped', label: '已发货', icon: Van, color: '#2f80ed' },
  { key: 'signed', label: '已签收', icon: CircleCheck, color: '#13c2c2' }
]

async function load() {
  loading.value = true
  try {
    stats.value = await merchantStats()
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)
</script>

<template>
  <div v-loading="loading" class="dashboard">
    <el-alert
      v-if="stats.pendingShip > 0"
      :title="`您有 ${stats.pendingShip} 笔订单待发货，请尽快处理（${'48'} 小时未发货将自动退款）`"
      type="warning"
      :closable="false"
      show-icon
      class="alert"
    />

    <el-row :gutter="16" class="stat-row">
      <el-col v-for="c in cards" :key="c.key" :span="6">
        <el-card shadow="hover" class="stat-card" @click="router.push('/merchant/' + (c.key === 'pendingShip' || c.key === 'shipped' || c.key === 'signed' || c.key === 'orderTotal' ? 'orders' : 'products'))">
          <div class="stat-icon" :style="{ background: c.color }">
            <el-icon><component :is="c.icon" /></el-icon>
          </div>
          <div class="stat-meta">
            <div class="stat-num">{{ stats[c.key] }}</div>
            <div class="stat-label">{{ c.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="quick">
      <template #header><b>快捷操作</b></template>
      <div class="quick-btns">
        <el-button type="primary" @click="router.push('/merchant/products')">上架商品</el-button>
        <el-button type="warning" @click="router.push('/merchant/orders')">处理订单发货</el-button>
        <el-button @click="router.push('/merchant/shop')">店铺设置</el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.alert {
  margin-bottom: 16px;
  border-radius: 8px;
}
.stat-row {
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
.quick {
  border-radius: 10px;
}
.quick-btns {
  display: flex;
  gap: 12px;
}
</style>
