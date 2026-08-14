<script setup>
/**
 * 订单管理 & 发货 —— 文档 4.2.5 / 4.2.6。
 * 待发货订单优先展示并提示；发货填写物流单号；超时未发货由定时任务自动退款。
 */
import { ref, onMounted } from 'vue'
import { merchantOrders, shipOrder } from '../../api/order'
import { ORDER_STATUS, ORDER_STATUS_MAP, SHIP_TIMEOUT_HOURS } from '../../utils/constants'
import { Van } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const list = ref([])
const pendingCount = ref(0)
const statusFilter = ref('')

const shipVisible = ref(false)
const shipRow = ref(null)
const shipNo = ref('')
const shipping = ref(false)

const tabs = [
  { label: '全部', value: '' },
  { label: '待发货', value: ORDER_STATUS.UN_SHIPPED },
  { label: '已发货', value: ORDER_STATUS.SHIPPED },
  { label: '已签收', value: ORDER_STATUS.SIGNED }
]

async function load() {
  loading.value = true
  try {
    const res = await merchantOrders({ status: statusFilter.value })
    list.value = res.list
    pendingCount.value = res.pendingCount
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)

function statusMeta(s) {
  return ORDER_STATUS_MAP[s] || { label: s, type: 'info' }
}
function remainHours(o) {
  if (o.status !== ORDER_STATUS.UN_SHIPPED) return null
  const diff = new Date(o.shipDeadline).getTime() - Date.now()
  return Math.max(0, diff / 3600000)
}
function openShip(row) {
  shipRow.value = row
  shipNo.value = ''
  shipVisible.value = true
}
async function doShip() {
  if (!shipNo.value.trim()) {
    ElMessage.warning('请填写物流单号')
    return
  }
  shipping.value = true
  try {
    await shipOrder(shipRow.value.id, { shipNo: shipNo.value.trim() })
    ElMessage.success('发货成功，物流跟踪已启动')
    shipVisible.value = false
    load()
  } catch (e) {
    ElMessage.error(e.message || '发货失败')
  } finally {
    shipping.value = false
  }
}
</script>

<template>
  <div class="order-manage">
    <el-alert
      v-if="pendingCount > 0"
      :title="`您有 ${pendingCount} 笔订单待发货，请尽快处理（${SHIP_TIMEOUT_HOURS} 小时未发货将自动退款）`"
      type="warning"
      :closable="false"
      show-icon
      class="alert"
    />

    <el-card shadow="never" class="head">
      <el-tabs v-model="statusFilter" @tab-change="load">
        <el-tab-pane v-for="t in tabs" :key="t.value" :label="t.label" :name="t.value" />
      </el-tabs>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="prod-cell">
              <img :src="row.productImage" class="thumb" />
              <div>
                <div class="p-name">{{ row.productName }}</div>
                <div class="p-meta">买家：{{ row.buyerName }} · ×{{ row.quantity }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="110">
          <template #default="{ row }"><span class="price">¥{{ Number(row.amount).toFixed(2) }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusMeta(row.status).type" size="small">{{ statusMeta(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="180" prop="createdAt" />
        <el-table-column label="物流单号" width="160">
          <template #default="{ row }">{{ row.shipNo || '—' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <span v-if="remainHours(row) !== null" class="warn">剩 {{ remainHours(row).toFixed(1) }}h</span>
            <el-button v-if="row.status === ORDER_STATUS.UN_SHIPPED" type="primary" size="small" :icon="Van" @click="openShip(row)">发货</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="shipVisible" title="发货" width="420px">
      <el-form label-width="90px">
        <el-form-item label="订单号">
          <span>{{ shipRow && shipRow.orderNo }}</span>
        </el-form-item>
        <el-form-item label="物流单号">
          <el-input v-model="shipNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipVisible = false">取消</el-button>
        <el-button type="primary" :loading="shipping" @click="doShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.alert {
  border-radius: 8px;
  margin-bottom: 14px;
}
.head {
  border-radius: 10px;
  margin-bottom: 14px;
}
.head :deep(.el-tabs__header) {
  margin-bottom: 0;
}
.table-card {
  border-radius: 10px;
}
.prod-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.thumb {
  width: 48px;
  height: 48px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid var(--border);
}
.p-name {
  font-size: 14px;
}
.p-meta {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
}
.warn {
  font-size: 12px;
  color: var(--warning);
  margin-right: 8px;
}
</style>
