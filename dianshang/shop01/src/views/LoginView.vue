<script setup>
/**
 * 登录注册页 —— 文档 2.3 双板块设计（切换式）
 * 顶部角色切换：买家 / 商家
 * 登录 / 注册 通过「去注册 / 去登录」切换，单一卡片完成
 * 管理员 / 客服通过底部独立入口进入（不暴露在 C 端登录页）。
 */
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { User, Shop, Lock, Phone, ArrowRight } from '@element-plus/icons-vue'
import { userLogin, userRegister, merchantLogin, merchantRegister } from '../api/auth'
import { ElMessage } from 'element-plus'
const logoImg = '/logo.png'

const router = useRouter()
const store = useStore()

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

// 角色切换：user（买家）/ merchant（商家）
const role = ref('user')
// 模式切换：login / register
const mode = ref('login')
const loading = ref(false)

const form = reactive({ phone: '', password: '', extra: '' })
const formRef = ref(null)

const extraLabel = computed(() => (role.value === 'merchant' ? '店铺名称' : '昵称'))
const extraIcon = computed(() => (role.value === 'merchant' ? Shop : User))

const rules = computed(() => ({
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  extra: [{ required: true, message: `请输入${extraLabel.value}`, trigger: 'blur' }]
}))

const submitText = computed(() => {
  if (role.value === 'merchant') return mode.value === 'login' ? '登 录' : '开店注册'
  return mode.value === 'login' ? '登 录' : '注 册'
})

const tipText = computed(() =>
  mode.value === 'login' ? '还没有账号？去注册' : '已有账号？去登录'
)

function switchRole(r) {
  if (r === role.value) return
  role.value = r
  resetForm()
}

function toggleMode() {
  mode.value = mode.value === 'login' ? 'register' : 'login'
  resetForm()
}

function resetForm() {
  form.phone = ''
  form.password = ''
  form.extra = ''
  formRef.value?.clearValidate()
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const isUser = role.value === 'user'
    const isLogin = mode.value === 'login'
    let res
    if (isUser) {
      res = isLogin
        ? await userLogin({ phone: form.phone, password: form.password })
        : await userRegister({ phone: form.phone, password: form.password, nickname: form.extra })
    } else {
      res = isLogin
        ? await merchantLogin({ phone: form.phone, password: form.password })
        : await merchantRegister({ phone: form.phone, password: form.password, shopName: form.extra })
    }
    ElMessage.success(
      isLogin ? '登录成功' : (isUser ? '注册成功' : '注册成功，请完善店铺信息')
    )
    store.dispatch('auth/setAuth', res)
    router.replace(res.role === 'ROLE_MERCHANT' ? '/merchant' : '/user')
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    loading.value = false
  }
}

const demoUser = { phone: '13900000001', password: '123456' }
const demoMerchant = { phone: '13800000001', password: '123456' }
function fillDemo() {
  if (role.value === 'user') {
    Object.assign(form, demoUser)
  } else {
    Object.assign(form, demoMerchant)
    form.extra = '我的数码小店'
  }
}
</script>

<template>
  <div class="login-page">
    <!-- 左侧背景图片区域 -->
    <div class="bg-panel">
      <img
        :src="bgImages[currentBgIndex]"
        :class="['bg-image', { 'bg-fade-in': bgVisible }]"
        alt=""
      />
      <!-- 模糊渐变遮罩 -->
      <div class="bg-overlay"></div>
      <!-- 左上角 logo + 品牌名 -->
      <div class="brand-corner">
        <img :src="logoImg" alt="logo" class="brand-logo" />
        <span class="brand-name">优品</span>
      </div>
    </div>

    <!-- 右侧登录区域 -->
    <div class="right-panel">
      <div class="login-card">
        <div class="card-brand">
          <img src="/logo.png" alt="logo" class="card-logo" />
          <span>优品商城</span>
        </div>

        <!-- 角色切换 -->
        <div class="role-switch">
          <button
            type="button"
            class="role-btn"
            :class="{ active: role === 'user' }"
            @click="switchRole('user')"
          >
            <el-icon><User /></el-icon>
            <span>我是买家</span>
          </button>
          <button
            type="button"
            class="role-btn"
            :class="{ active: role === 'merchant' }"
            @click="switchRole('merchant')"
          >
            <el-icon><Shop /></el-icon>
            <span>我是商家</span>
          </button>
        </div>

        <p class="role-desc">
          {{ role === 'user' ? '逛商城 · 下单 · 查物流' : '开店 · 上架 · 发货' }}
        </p>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <el-form-item prop="phone">
            <el-input v-model="form.phone" placeholder="手机号 / 账号" :prefix-icon="Phone" size="large" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" size="large" show-password />
          </el-form-item>
          <el-form-item v-if="mode === 'register'" :prop="'extra'">
            <el-input v-model="form.extra" :placeholder="extraLabel" :prefix-icon="extraIcon" size="large" />
          </el-form-item>

          <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleSubmit">
            {{ submitText }}
          </el-button>
        </el-form>

        <div class="mode-toggle">
          <el-link type="primary" :underline="false" @click="toggleMode">{{ tipText }}</el-link>
          <el-link type="info" :underline="false" @click="fillDemo">一键填充演示账号</el-link>
        </div>

        <div class="extra-entry">
          <span>其他角色入口：</span>
          <router-link to="/admin/login">管理员后台</router-link>
          <i>·</i>
          <router-link to="/support/login">客服工作台</router-link>
        </div>
      </div>

      <div class="copyright">
        <el-icon><ArrowRight /></el-icon>
        © 2026 优品商城 · 多角色电商平台
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  overflow: hidden;
}

/* ===== 左侧背景面板 ===== */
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
.bg-fade-in {
  opacity: 1;
}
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

/* 左上角 logo + 品牌名 */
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

/* ===== 右侧登录面板 ===== */
.right-panel {
  width: 42%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f5efe6;
  padding: 20px 60px 20px 20px;
}
.login-card {
  width: 400px;
  max-width: 100%;
  background: #fff;
  border-radius: 16px;
  padding: 36px 36px 28px;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.08);
}
.card-brand {
  text-align: center;
  font-size: 22px;
  font-weight: 700;
  color: var(--brand);
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}
.card-logo {
  width: 32px;
  height: 32px;
  object-fit: contain;
}
.role-switch {
  display: flex;
  background: #f3f4f6;
  border-radius: 12px;
  padding: 5px;
  gap: 5px;
}
.role-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border: none;
  background: transparent;
  padding: 11px 0;
  border-radius: 9px;
  font-size: 15px;
  font-weight: 600;
  color: #6b7280;
  cursor: pointer;
  transition: all 0.25s;
}
.role-btn .el-icon {
  font-size: 17px;
}
.role-btn.active {
  background: #fff;
  color: var(--brand);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}
.role-desc {
  text-align: center;
  font-size: 13px;
  color: var(--text-secondary);
  margin: 16px 0 20px;
}
.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
  margin-top: 4px;
}
.mode-toggle {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 14px;
  font-size: 13px;
}
.extra-entry {
  margin-top: 22px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
  text-align: center;
  color: #9ca3af;
  font-size: 13px;
}
.extra-entry a {
  color: var(--brand);
  margin: 0 4px;
}
.extra-entry i {
  color: #d1d5db;
  font-style: normal;
}
.copyright {
  margin-top: 16px;
  color: #9ca3af;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
