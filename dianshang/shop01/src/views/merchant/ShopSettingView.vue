<script setup>
/**
 * 店铺设置 —— 文档 4.2.1 店铺命名（合规校验，禁用违规词）。
 */
import { ref, onMounted } from 'vue'
import { getMerchantProfile, updateMerchantProfile } from '../../api/merchant'
import { ElMessage } from 'element-plus'

const profile = ref({ shopName: '' })
const shopName = ref('')
const saving = ref(false)
const BANNED = ['假货', '高仿', '微商', '彩票', '赌博', '色情']

async function load() {
  try {
    profile.value = await getMerchantProfile()
    shopName.value = profile.value.shopName || ''
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  }
}
onMounted(load)

function validate(name) {
  if (!name.trim()) return '店铺名称不能为空'
  if (name.length > 30) return '店铺名称不超过 30 字'
  const hit = BANNED.find((w) => name.includes(w))
  if (hit) return `店铺名称包含违规词「${hit}」，请修改`
  return ''
}

async function save() {
  const err = validate(shopName.value)
  if (err) {
    ElMessage.warning(err)
    return
  }
  saving.value = true
  try {
    await updateMerchantProfile({ shopName: shopName.value.trim() })
    ElMessage.success('店铺名称已保存')
    load()
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="shop-setting">
    <el-card shadow="never" class="card">
      <template #header><b>店铺设置</b></template>
      <el-form label-width="100px" style="max-width: 480px">
        <el-form-item label="店铺名称">
          <el-input v-model="shopName" placeholder="请输入店铺名称（1-30 字）" maxlength="30" show-word-limit />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">保存</el-button>
        </el-form-item>
      </el-form>
      <el-alert
        type="info"
        :closable="false"
        title="命名规范"
        description="店铺名称将作为商品展示的归属信息；系统禁用违规词，提交后将进行合规校验。"
      />
    </el-card>
  </div>
</template>

<style scoped>
.card {
  border-radius: 10px;
}
</style>
