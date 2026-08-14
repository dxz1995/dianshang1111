<script setup>
/**
 * 我的订单 —— 文档 4.3.3 / 4.3.4。
 * 状态分栏 + 订单卡 + 48h 发货倒计时提示 + 查看物流 + 联系客服。
 */
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { userOrders } from '../../api/order'
import { ORDER_STATUS_MAP, ORDER_STATUS, SHIP_TIMEOUT_HOURS } from '../../utils/constants'
import SupportDialog from '../../components/SupportDialog.vue'
import { Van, Refresh, CircleCheck } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const orders = ref([])
const supportVisible = ref(false)
const supportOrderId = ref(null)
const activeTab = ref('all')

async function load() {
  loading.value = true
  try {
    orders.value = await userOrders()
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)
watch(() => route.path, () => { if (route.path === '/user/orders') load() })

const tabs = computed(() => [
  { key: 'all', label: '全部', count: orders.value.length },
  { key: 'unshipped', label: '待发货', count: orders.value.filter((o) => o.status === ORDER_STATUS.UN_SHIPPED).length },
  { key: 'shipped', label: '运输中', count: orders.value.filter((o) => o.status === ORDER_STATUS.SHIPPED).length },
  { key: 'signed', label: '已签收', count: orders.value.filter((o) => o.status === ORDER_STATUS.SIGNED).length },
  { key: 'refund', label: '退款完成', count: orders.value.filter((o) => o.status === ORDER_STATUS.REFUNDED || o.status === ORDER_STATUS.AUTO_REFUNDED).length }
])
const filtered = computed(() => {
  if (activeTab.value === 'all') return orders.value
  if (activeTab.value === 'unshipped') return orders.value.filter((o) => o.status === ORDER_STATUS.UN_SHIPPED)
  if (activeTab.value === 'shipped') return orders.value.filter((o) => o.status === ORDER_STATUS.SHIPPED)
  if (activeTab.value === 'signed') return orders.value.filter((o) => o.status === ORDER_STATUS.SIGNED)
  if (activeTab.value === 'refund') return orders.value.filter((o) => o.status === ORDER_STATUS.REFUNDED || o.status === ORDER_STATUS.AUTO_REFUNDED)
  return orders.value
})

function remainHours(o) {
  if (o.status !== ORDER_STATUS.UN_SHIPPED) return null
  const diff = new Date(o.shipDeadline).getTime() - Date.now()
  return Math.max(0, diff / 3600000)
}
function statusTag(s) {
  return ORDER_STATUS_MAP[s] || { label: s, type: 'info' }
}
function openSupport(orderId) {
  supportOrderId.value = orderId
  supportVisible.value = true
}
</script>

<template>
  <div v-loading="loading" class="orders page-container">
    <div class="ui-card">
      <div class="head">
        <h1>我的订单与物流</h1>
        <p>订单、收货地址、购物车和浏览记录已按你的账号独立初始化与保存。</p>
      </div>

      <div class="tabs">
        <button
          v-for="t in tabs"
          :key="t.key"
          class="tab"
          :class="{ active: activeTab === t.key }"
          @click="activeTab = t.key"
        >{{ t.label }} ({{ t.count }})</button>
      </div>

      <el-empty v-if="!filtered.length" description="暂无订单" />

      <div v-for="o in filtered" :key="o.id" class="order">
        <div class="o-top">
          <span class="o-no">订单号：{{ o.orderNo }}</span>
          <span class="o-time">{{ o.createdAt }}</span>
          <el-tag :type="statusTag(o.status).type" size="small" effect="light">{{ statusTag(o.status).label }}</el-tag>
        </div>
        <div class="o-body">
          <img :src="o.productImage" class="o-img" />
          <div class="o-info">
            <div class="o-name">{{ o.productName }}</div>
            <div class="o-meta">单价 ¥{{ Number(o.price).toFixed(2) }} × {{ o.quantity }} · {{ o.shopName }}</div>
          </div>
          <div class="o-amount price">¥{{ Number(o.amount).toFixed(2) }}</div>
        </div>
        <div class="o-bottom">
          <span v-if="remainHours(o) !== null" class="warn">
            <el-icon><Van /></el-icon> 距自动退款还剩 {{ remainHours(o).toFixed(1) }} 小时（{{ SHIP_TIMEOUT_HOURS }}h 未发货自动退款）
          </span>
          <span v-else-if="o.status === ORDER_STATUS.AUTO_REFUNDED || o.status === ORDER_STATUS.REFUNDED" class="refunded">
            <el-icon><Refresh /></el-icon> 已自动原路退款
          </span>
          <span v-else class="muted"><el-icon><CircleCheck /></el-icon> 交易正常</span>
          <div class="o-actions">
            <el-button
              v-if="o.status === ORDER_STATUS.SHIPPED || o.status === ORDER_STATUS.SIGNED"
              size="small"
              @click="router.push('/user/logistics/' + o.id)"
            >查看物流</el-button>
            <el-button size="small" plain @click="openSupport(o.id)">联系客服</el-button>
          </div>
        </div>
      </div>
    </div>

    <SupportDialog v-model="supportVisible" :related-order-id="supportOrderId" />
  </div>
</template>

<style scoped>
.orders {
  min-height: 400px;
}
.head h1 {
  margin: 0;
  font-size: 22px;
  font-weight: 800;
  color: #0f172a;
}
.head p {
  margin: 6px 0 0;
  font-size: 13px;
  color: var(--text-secondary);
}
.tabs {
  display: flex;
  gap: 6px;
  margin: 18px 0 16px;
  border-bottom: 1px solid var(--border);
  flex-wrap: wrap;
}
.tab {
  border: none;
  background: transparent;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  padding: 10px 4px;
  margin-right: 18px;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: color 0.2s;
}
.tab:hover {
  color: var(--brand);
}
.tab.active {
  color: var(--brand);
  border-bottom-color: var(--brand);
}
.order {
  border: 1px solid var(--border);
  border-radius: var(--radius);
  margin-bottom: 14px;
  overflow: hidden;
  transition: box-shadow 0.2s;
}
.order:hover {
  box-shadow: var(--shadow-card);
}
.o-top {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #f8fafc;
  padding: 10px 16px;
  font-size: 13px;
  color: var(--text-secondary);
}
.o-body {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
}
.o-img {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 12px;
  border: 1px solid var(--border);
  flex-shrink: 0;
}
.o-info {
  flex: 1;
  min-width: 0;
}
.o-name {
  font-size: 15px;
  font-weight: 600;
  color: #0f172a;
}
.o-meta {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 6px;
}
.o-amount {
  font-size: 18px;
}
.o-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-top: 1px solid #f1f5f9;
  font-size: 13px;
}
.warn {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #b45309;
  background: #fffbeb;
  padding: 6px 12px;
  border-radius: 8px;
}
.warn .el-icon {
  font-size: 15px;
}
.refunded {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #047857;
  background: #ecfdf5;
  padding: 6px 12px;
  border-radius: 8px;
}
.refunded .el-icon {
  font-size: 15px;
}
.muted {
  display: flex;
  align-items: center;
  gap: 5px;
  color: var(--text-secondary);
}
.muted .el-icon {
  font-size: 15px;
}
.o-actions {
  display: flex;
  gap: 10px;
}
</style>
