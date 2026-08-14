<script setup>
/**
 * 平台管理 —— 文档 4.4.3（商家管理 / 用户管理 / 商品类型字典维护）。
 */
import { ref, onMounted } from 'vue'
import { adminMerchants, adminUsers, banMerchant } from '../../api/admin'
import { getCategories } from '../../api/product'
import { ElMessage, ElMessageBox } from 'element-plus'

const merchants = ref([])
const users = ref([])
const categories = ref([])

async function loadMerchants() {
  try {
    merchants.value = await adminMerchants()
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  }
}
async function loadUsers() {
  try {
    users.value = await adminUsers()
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  }
}
async function loadCategories() {
  try {
    categories.value = await getCategories()
  } catch (e) { /* ignore */ }
}
onMounted(() => {
  loadMerchants()
  loadUsers()
  loadCategories()
})

async function toggleBan(row) {
  const action = row.status === 1 ? '封禁' : '解封'
  try {
    await ElMessageBox.confirm(`确认${action}商家「${row.shopName}」？`, action, { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await banMerchant(row.id)
    ElMessage.success(`${action}成功`)
    loadMerchants()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}
</script>

<template>
  <div class="platform">
    <el-tabs type="card">
      <el-tab-pane label="商家管理">
        <el-table :data="merchants" style="width: 100%">
          <el-table-column label="ID" width="80" prop="id" />
          <el-table-column label="店铺名称" prop="shopName" />
          <el-table-column label="账号" prop="phone" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                {{ row.status === 1 ? '正常' : '已封禁' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button size="small" :type="row.status === 1 ? 'danger' : 'success'" plain @click="toggleBan(row)">
                {{ row.status === 1 ? '封禁' : '解封' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="用户管理">
        <el-table :data="users" style="width: 100%">
          <el-table-column label="ID" width="80" prop="id" />
          <el-table-column label="昵称" prop="nickname" />
          <el-table-column label="账号" prop="phone" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="商品类型字典">
        <el-alert type="info" :closable="false" class="dict-tip" title="商品类型字典" description="预设类型 + 可扩展（商家可申请新类型，管理员审核后纳入字典，全局可用）。" />
        <div class="cat-list">
          <el-tag v-for="c in categories" :key="c.id" size="large" class="cat-tag" :type="c.status === 1 ? 'primary' : 'info'">
            {{ c.name }}
          </el-tag>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style scoped>
.platform {
  background: #fff;
  border-radius: 10px;
  padding: 16px 20px;
}
.dict-tip {
  margin-bottom: 16px;
}
.cat-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.cat-tag {
  font-size: 14px;
  padding: 6px 14px;
}
</style>
