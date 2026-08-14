<script setup>
/**
 * 物流详情 —— 文档 4.3.4（待发货 → 已发货 → 运输中 → 已签收）。
 */
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { orderLogistics } from '../../api/order'
import { LOGISTICS_STATUS_MAP, ORDER_STATUS_MAP } from '../../utils/constants'
import { ArrowLeft } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const data = ref(null)

async function load() {
  loading.value = true
  try {
    data.value = await orderLogistics(route.params.id)
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)

function nodeType(status) {
  return (LOGISTICS_STATUS_MAP[status] || { type: 'info' }).type
}
function nodeLabel(status) {
  return (LOGISTICS_STATUS_MAP[status] || { label: status }).label
}
function orderStatusLabel(s) {
  return (ORDER_STATUS_MAP[s] || { label: s }).label
}
</script>

<template>
  <div v-loading="loading" class="logistics page-container">
    <button class="back" @click="router.back()"><el-icon><ArrowLeft /></el-icon> 返回订单</button>

    <div v-if="data" class="box">
      <div class="ui-card order-card">
        <h3 class="card-title">订单信息</h3>
        <div class="o-row"><span>订单号</span><b>{{ data.order.orderNo }}</b></div>
        <div class="o-row"><span>物流单号</span><b>{{ data.order.shipNo || '—' }}</b></div>
        <div class="o-row">
          <span>订单状态</span>
          <el-tag size="small" :type="(ORDER_STATUS_MAP[data.order.status] || {}).type" effect="light">{{ orderStatusLabel(data.order.status) }}</el-tag>
        </div>
        <div class="o-row"><span>承运商</span><b>{{ data.order.carrier || '平台物流' }}</b></div>
      </div>

      <div class="ui-card track-card">
        <h3 class="card-title">物流轨迹</h3>
        <el-empty v-if="!data.tracks.length" description="暂无物流信息" />
        <el-timeline v-else>
          <el-timeline-item
            v-for="(t, i) in data.tracks"
            :key="t.id"
            :type="i === data.tracks.length - 1 ? nodeType(t.status) : ''"
            :timestamp="t.occurredAt"
          >
            <div class="track-status">{{ nodeLabel(t.status) }}</div>
            <div class="track-detail">{{ t.detail }}</div>
            <div class="track-loc">{{ t.location }}</div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </div>
  </div>
</template>

<style scoped>
.logistics {
  min-height: 400px;
}
.back {
  display: flex;
  align-items: center;
  gap: 4px;
  border: none;
  background: transparent;
  color: var(--text-secondary);
  font-size: 14px;
  cursor: pointer;
  padding: 4px 0;
  margin-bottom: 14px;
}
.back:hover {
  color: var(--brand);
}
.back .el-icon {
  font-size: 16px;
}
.box {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 20px;
  align-items: start;
}
.card-title {
  margin: 0 0 14px;
  font-size: 16px;
  font-weight: 700;
  color: #0f172a;
}
.order-card {
  padding: 20px 22px;
}
.track-card {
  padding: 20px 24px;
}
.o-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px dashed var(--border);
  font-size: 14px;
}
.o-row:last-child {
  border-bottom: none;
}
.o-row span {
  color: var(--text-secondary);
}
.track-status {
  font-weight: 700;
  color: #0f172a;
}
.track-detail {
  font-size: 13px;
  color: #475569;
  margin: 4px 0;
}
.track-loc {
  font-size: 12px;
  color: var(--text-secondary);
}
@media (max-width: 760px) {
  .box {
    grid-template-columns: 1fr;
  }
}
</style>
