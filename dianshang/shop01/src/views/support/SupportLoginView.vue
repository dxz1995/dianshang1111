<script setup>
/**
 * 客服登录（独立入口，文档 2.3）。
 */
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { Lock, User, Service } from '@element-plus/icons-vue'
import { supportLogin } from '../../api/auth'
import { ElMessage } from 'element-plus'
const logoImg = '/logo.png'

const router = useRouter()
const store = useStore()
const loading = ref(false)
const form = reactive({ phone: 'support', password: 'support123' })
const formRef = ref(null)
const rules = {
  phone: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 背景图片轮播
const bgImages = [
  '/bj/9fd87924fa6d00c9ab9bd5b536b26a47.jpg',
  '/bj/e9d8a174727df8aa372a8455f789e42a.jpg',
  '/bj/28c8df574df930829dc76261635f43fc.jpg',
  '/bj/3778260c4091915f2390d1cae7458523.jpg',
  '/bj/69254ebd7a4dd938c76e8c73ffd7f4a7.jpg'
]
const currentBgIndex = ref(0)
const bgVisible = ref(true)
let timer = null

function nextBg() {
  bgVisible.value = false
  setTimeout(() => {
    currentBgIndex.value = (currentBgIndex.value + 1) % bgImages.length
    bgVisible.value = true
  }, 600)
}
onMounted(() => { timer = setInterval(nextBg, 5000) })
onUnmounted(() => { clearInterval(timer) })

async function submit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await supportLogin({ ...form })
    store.dispatch('auth/setAuth', res)
    ElMessage.success('登录成功')
    router.replace('/support')
  } catch (e) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="support-login">
    <!-- 左侧背景 -->
    <div class="bg-panel">
      <img :src="bgImages[currentBgIndex]" :class="['bg-image', { 'bg-fade-in': bgVisible }]" alt="" />
      <div class="bg-overlay"></div>
      <div class="brand-corner">
        <img :src="logoImg" alt="logo" class="brand-logo" />
        <span class="brand-name">优品</span>
      </div>
    </div>

    <!-- 右侧登录 -->
    <div class="right-panel">
      <el-card class="box" shadow="always">
        <div class="title"><img src="/logo.png" alt="logo" class="card-logo" /> 客服工作台</div>
        <p class="sub">人工客服专用入口（仅受理商品相关问题）</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item prop="phone">
            <el-input v-model="form.phone" placeholder="客服账号" :prefix-icon="User" size="large" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" size="large" show-password />
          </el-form-item>
          <el-button type="primary" size="large" class="btn" :loading="loading" @click="submit">登 录</el-button>
        </el-form>
        <div class="back"><router-link to="/login">← 返回用户/商家登录</router-link></div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.support-login {
  min-height: 100vh;
  display: flex;
  overflow: hidden;
}
.bg-panel {
  position: relative;
  width: 58%;
  min-height: 100vh;
  overflow: hidden;
}
.bg-image {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  opacity: 0;
  transition: opacity 0.8s ease-in-out;
}
.bg-fade-in { opacity: 1; }
.bg-overlay {
  position: absolute;
  inset: 0;
  z-index: 1;
  pointer-events: none;
  box-shadow: inset 0 0 80px 40px rgba(0,0,0,0.15);
  background:
    linear-gradient(to right, transparent 88%, rgba(245,240,230,0.85) 95%, rgba(245,240,230,1) 100%),
    linear-gradient(to bottom, transparent 75%, rgba(245,240,230,0.5) 100%),
    linear-gradient(to top, transparent 80%, rgba(245,240,230,0.3) 100%);
}
.brand-corner {
  position: absolute;
  top: 20px;
  left: 24px;
  display: flex;
  align-items: center;
  gap: 10px;
  z-index: 2;
}
.brand-logo {
  width: 38px;
  height: 38px;
  object-fit: contain;
  -webkit-mask-image: radial-gradient(circle, black 60%, transparent 95%);
  mask-image: radial-gradient(circle, black 60%, transparent 95%);
}
.brand-name {
  font-size: 34px;
  font-weight: 900;
  color: #000;
  font-family: "STXingkai", "华文行楷", "KaiTi", "楷体", "SimHei", "Microsoft YaHei", serif;
  letter-spacing: 8px;
  text-shadow: 0 2px 12px rgba(255,255,255,0.5);
}
.right-panel {
  width: 42%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5efe6;
  padding: 20px;
}
.box {
  width: 380px;
  border-radius: 14px;
}
.title {
  font-size: 22px;
  font-weight: 700;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
.card-logo {
  width: 28px;
  height: 28px;
  object-fit: contain;
}
.sub {
  text-align: center;
  color: var(--text-secondary);
  margin: 4px 0 20px;
  font-size: 13px;
}
.btn {
  width: 100%;
  letter-spacing: 4px;
}
.back {
  text-align: center;
  margin-top: 14px;
  font-size: 13px;
}
</style>
