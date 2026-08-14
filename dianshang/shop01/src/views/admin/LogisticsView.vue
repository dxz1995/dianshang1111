<script setup>
/**
 * 物流监控 —— 文档 4.4.2（全平台物流看板 + 异常监控）。
 */
import { ref, onMounted, computed } from 'vue'
import { adminLogistics } from '../../api/admin'
import { ORDER_STATUS_MAP, LOGISTICS_STATUS_MAP } from '../../utils/constants'
import { Warning } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const list = ref([])
const onlyAbnormal = ref(false)

async function load() {
  loading.value = true
  try {
    list.value = await adminLogistics()
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)

const abnormalCount = computed(() => list.value.filter((o) => o.abnormal).length)
const display = computed(() => (onlyAbnormal.value ? list.value.filter((o) => o.abnormal) : list.value))

function orderStatus(s) {
  return (ORDER_STATUS_MAP[s] || { label: s }).label
}
function lastNodeLabel(s) {
  return (LOGISTICS_STATUS_MAP[s] || { label: s || '待发货' }).label
}
</script>

<template>
  <div class="logistics-monitor">
    <el-card shadow="never" class="card">
      <template #header>
        <div class="head">
          <b>物流监控</b>
          <div class="head-right">
            <el-tag type="danger" :icon="Warning">异常 {{ abnormalCount }}</el-tag>
            <el-switch v-model="onlyAbnormal" active-text="仅看异常" />
            <el-button size="small" @click="load">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="display" style="width: 100%">
        <el-table-column label="订单号" width="180" prop="orderNo" />
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <div class="prod-cell">
              <img :src="row.productImage" class="thumb" />
              <span>{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="(ORDER_STATUS_MAP[row.status] || {}).type">{{ orderStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最新轨迹" min-width="260">
          <template #default="{ row }">
            <div class="track">
              <el-tag size="small" :type="(LOGISTICS_STATUS_MAP[row.lastStatus] || {}).type || 'info'">{{ lastNodeLabel(row.lastStatus) }}</el-tag>
              <span class="detail">{{ row.lastDetail }}</span>
              <span class="loc">{{ row.lastLocation }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="异常" width="90">
          <template #default="{ row }">
            <el-tag v-if="row.abnormal" type="danger" size="small">异常</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.card {
  border-radius: 10px;
}
.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.head-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.prod-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}
.thumb {
  width: 40px;
  height: 40px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid var(--border);
}
.track {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.detail {
  font-size: 13px;
  color: #555;
}
.loc {
  font-size: 12px;
  color: var(--text-secondary);
}
</style>
