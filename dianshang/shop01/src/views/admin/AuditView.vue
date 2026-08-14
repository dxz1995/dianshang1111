<script setup>
/**
 * 商品审核 —— 文档 4.4.1。
 * 展示待审核商品，支持通过 / 驳回（驳回需填理由）。支持按商家筛选。
 */
import { ref, onMounted } from 'vue'
import { pendingAudits, auditProduct } from '../../api/audit'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const rejectVisible = ref(false)
const rejectRow = ref(null)
const rejectReason = ref('')

async function load() {
  loading.value = true
  try {
    list.value = await pendingAudits()
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)

async function pass(row) {
  try {
    await ElMessageBox.confirm(`确认通过「${row.name}」？通过后用户端可见`, '通过审核', { type: 'success' })
  } catch (e) {
    return
  }
  try {
    await auditProduct(row.id, { action: 'pass' })
    ElMessage.success('已通过')
    load()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}
function openReject(row) {
  rejectRow.value = row
  rejectReason.value = ''
  rejectVisible.value = true
}
async function doReject() {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请填写驳回理由')
    return
  }
  try {
    await auditProduct(rejectRow.value.id, { action: 'reject', reason: rejectReason.value.trim() })
    ElMessage.success('已驳回，已通知商家')
    rejectVisible.value = false
    load()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}
</script>

<template>
  <div class="audit">
    <el-card shadow="never" class="card">
      <template #header>
        <div class="head">
          <b>商品审核</b>
          <span class="count">待审核 {{ list.length }} 件</span>
        </div>
      </template>

      <el-empty v-if="!list.length && !loading" description="暂无待审核商品" />

      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column label="商品" min-width="260">
          <template #default="{ row }">
            <div class="prod-cell">
              <img :src="row.images && row.images[0]" class="thumb" />
              <div>
                <div class="p-name">{{ row.name }}</div>
                <div class="p-meta">{{ row.categoryName }} · 店铺：{{ row.shopName }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="110">
          <template #default="{ row }"><span class="price">¥{{ Number(row.price).toFixed(2) }}</span></template>
        </el-table-column>
        <el-table-column label="标签" min-width="160">
          <template #default="{ row }">
            <el-tag v-for="t in (row.tags || []).slice(0, 4)" :key="t" size="small" class="tag">{{ t }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="描述" min-width="240">
          <template #default="{ row }">
            <el-popover trigger="hover" placement="top" :width="300">
              <div style="white-space: pre-wrap">{{ row.description || '无' }}</div>
              <template #reference>
                <span class="desc-preview">{{ (row.description || '无').slice(0, 20) }}…</span>
              </template>
            </el-popover>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="pass(row)">通过</el-button>
            <el-button size="small" type="danger" plain @click="openReject(row)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="rejectVisible" title="驳回商品" width="420px">
      <el-form label-width="80px">
        <el-form-item label="商品">
          <span>{{ rejectRow && rejectRow.name }}</span>
        </el-form-item>
        <el-form-item label="驳回理由">
          <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请填写驳回理由，将通知商家修改" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="doReject">确认驳回</el-button>
      </template>
    </el-dialog>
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
.count {
  font-size: 13px;
  color: var(--warning);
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
.tag {
  margin-right: 4px;
}
.desc-preview {
  color: var(--text-secondary);
  cursor: pointer;
}
</style>
