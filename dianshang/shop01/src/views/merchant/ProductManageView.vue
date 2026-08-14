<script setup>
/**
 * 商品管理 —— 文档 4.2.2~4.2.4。
 * 商品列表 + 上架弹窗（名称/类型/价格/图片/标签/描述）+ 编辑 + 下架。
 * 上架后进入「待审核」状态；关键字段（价格）修改需重新审核。
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { useStore } from 'vuex'
import { listProducts, createProduct, updateProduct, offlineProduct, getCategories, getTags } from '../../api/product'
import { PRODUCT_STATUS, PRODUCT_STATUS_MAP } from '../../utils/constants'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const store = useStore()
const merchantId = computed(() => (store.getters['auth/userInfo'] || {}).id)

const loading = ref(false)
const list = ref([])
const categories = ref([])
const tagOptions = ref([])
const statusFilter = ref('')

const dialogVisible = ref(false)
const dialogMode = ref('create') // create | edit
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null, name: '', categoryId: '', price: 0, images: [], tags: [], description: ''
})

const rules = {
  name: [{ required: true, message: '请输入商品名称（1-60 字）', trigger: 'blur' }, { max: 60, message: '不超过 60 字', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品类型', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const tabs = [
  { label: '全部', value: '' },
  { label: '待审核', value: PRODUCT_STATUS.PENDING },
  { label: '在售', value: PRODUCT_STATUS.ONLINE },
  { label: '已下架', value: PRODUCT_STATUS.OFFLINE },
  { label: '已驳回', value: PRODUCT_STATUS.REJECTED }
]

async function load() {
  loading.value = true
  try {
    const res = await listProducts({ merchantId: merchantId.value, status: statusFilter.value })
    list.value = res.list
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}
async function loadMeta() {
  try {
    categories.value = await getCategories()
    const t = await getTags()
    tagOptions.value = t.map((x) => x.name)
  } catch (e) { /* ignore */ }
}
onMounted(() => {
  loadMeta()
  load()
})

function openCreate() {
  dialogMode.value = 'create'
  Object.assign(form, { id: null, name: '', categoryId: '', price: 0, images: [], tags: [], description: '' })
  dialogVisible.value = true
}
function openEdit(row) {
  dialogMode.value = 'edit'
  Object.assign(form, {
    id: row.id, name: row.name, categoryId: row.categoryId,
    price: row.price, images: [...(row.images || [])], tags: [...(row.tags || [])], description: row.description || ''
  })
  dialogVisible.value = true
}
function statusMeta(s) {
  return PRODUCT_STATUS_MAP[s] || { label: s, type: 'info' }
}

// 模拟图片上传到对象存储（演示用，返回占位图 data-URI）
function genPlaceholder(label) {
  const svg = `<svg xmlns='http://www.w3.org/2000/svg' width='300' height='300'><rect width='100%' height='100%' fill='#2563eb'/><text x='50%' y='50%' font-size='28' fill='#fff' text-anchor='middle' dominant-baseline='middle'>${label}</text></svg>`
  return 'data:image/svg+xml;utf8,' + encodeURIComponent(svg)
}
function mockUpload(options) {
  const url = genPlaceholder((form.name || '商品').slice(0, 2))
  setTimeout(() => options.onSuccess({ url }), 200)
}
function handleRemove(file, fileList) {
  form.images = fileList.map((f) => f.url || f.response.url)
}
function handleSuccess(response, file, fileList) {
  form.images = fileList.map((f) => f.url || (f.response && f.response.url))
}

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = {
      name: form.name,
      categoryId: form.categoryId,
      price: Number(form.price),
      images: form.images,
      tags: form.tags,
      description: form.description
    }
    if (dialogMode.value === 'create') {
      await createProduct(payload)
      ElMessage.success('已提交，商品进入「待审核」')
    } else {
      await updateProduct(form.id, payload)
      ElMessage.success('保存成功（关键字段变更将重新审核）')
    }
    dialogVisible.value = false
    load()
  } catch (e) {
    ElMessage.error(e.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

async function offline(row) {
  try {
    await ElMessageBox.confirm(`确认下架「${row.name}」？下架后用户端不可见`, '下架商品', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await offlineProduct(row.id)
    ElMessage.success('已下架')
    load()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}
</script>

<template>
  <div class="product-manage">
    <el-card shadow="never" class="head">
      <div class="head-row">
        <el-tabs v-model="statusFilter" @tab-change="load">
          <el-tab-pane v-for="t in tabs" :key="t.value" :label="t.label" :name="t.value" />
        </el-tabs>
        <el-button type="primary" :icon="Plus" @click="openCreate">上架商品</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="prod-cell">
              <img :src="row.images && row.images[0]" class="thumb" />
              <div>
                <div class="p-name">{{ row.name }}</div>
                <div class="p-cat">{{ row.categoryName }}</div>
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
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusMeta(row.status).type" size="small">{{ statusMeta(row.status).label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== PRODUCT_STATUS.OFFLINE" size="small" type="danger" plain @click="offline(row)">下架</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 上架 / 编辑 弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'create' ? '上架商品' : '编辑商品'"
      width="640px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="1-60 字" maxlength="60" show-word-limit />
        </el-form-item>
        <el-form-item label="商品类型" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择类型" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" />
          <span class="unit">元</span>
        </el-form-item>
        <el-form-item label="商品图片">
          <el-upload
            list-type="picture-card"
            :auto-upload="true"
            :http-request="mockUpload"
            :on-remove="handleRemove"
            :on-success="handleSuccess"
            :file-list="form.images.map((u, i) => ({ uid: i, url: u }))"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="tip">演示环境：图片上传将生成占位图（真实环境存对象存储，库内仅存 URL）</div>
        </el-form-item>
        <el-form-item label="商品标签">
          <el-select
            v-model="form.tags"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="输入或选择标签"
            style="width: 100%"
          >
            <el-option v-for="t in tagOptions" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="详情页展示（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.head {
  border-radius: 10px;
  margin-bottom: 14px;
}
.head-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
.p-cat {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
}
.tag {
  margin-right: 4px;
}
.unit {
  margin-left: 8px;
  color: var(--text-secondary);
}
.tip {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 6px;
}
</style>
