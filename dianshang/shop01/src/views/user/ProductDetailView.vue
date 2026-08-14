<script setup>
/**
 * 商品详情 —— 文档 4.3.1 / 4.3.3。
 * 展示详情、加入购物车、立即购买（下单即视为已支付，进入待发货）。
 * 视觉对齐「集市优选」原型：审核通过角标 + 红色价格块 + 保障亮点 + 规格/购买。
 */
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { getProduct } from '../../api/product'
import { createOrder } from '../../api/order'
import { getDefaultAddress } from '../../api/address'
import SupportDialog from '../../components/SupportDialog.vue'
import AddressDialog from '../../components/AddressDialog.vue'
import { ArrowLeft, CircleCheck, Goods, Refresh, Shop, Star, MapLocation } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const store = useStore()

const product = ref(null)
const loading = ref(false)
const mainImg = ref('')
const quantity = ref(1)
const supportVisible = ref(false)
const addressVisible = ref(false)
const defaultAddr = ref(null)
const spec = ref('标准版')
const specOptions = ['标准版']

async function load() {
  loading.value = true
  try {
    product.value = await getProduct(route.params.id)
    mainImg.value = product.value.images[0]
    try { defaultAddr.value = await getDefaultAddress() } catch (e) { /* */ }
  } catch (e) {
    ElMessage.error(e.message || '商品加载失败')
  } finally {
    loading.value = false
  }
}
onMounted(load)

function addToCart() {
  if (!product.value) return
  store.commit('cart/ADD_ITEM', {
    productId: product.value.id,
    name: product.value.name,
    price: product.value.price,
    image: product.value.images[0],
    shopName: product.value.shopName,
    quantity: quantity.value
  })
  ElMessage.success('已加入购物车')
}

async function buyNow() {
  if (!product.value) return
  // 如果有默认地址直接下单，否则弹窗添加
  if (defaultAddr.value) {
    await doBuy(defaultAddr.value.id)
  } else {
    addressVisible.value = true
  }
}

async function doBuy(addressId) {
  try {
    await createOrder({ productId: product.value.id, quantity: quantity.value, addressId })
    ElMessage.success('下单成功，已进入待发货')
    router.push('/user/orders')
  } catch (e) {
    ElMessage.error(e.message || '下单失败')
  }
}

async function onAddressSaved(form) {
  try {
    const { createAddress } = await import('../../api/address')
    const addr = await createAddress({ ...form, isDefault: true })
    defaultAddr.value = addr
    addressVisible.value = false
    await doBuy(addr.id)
  } catch (e) {
    ElMessage.error(e.message || '地址保存失败')
  }
}
</script>

<template>
  <div v-loading="loading" class="detail page-container">
    <button class="back" @click="router.back()"><el-icon><ArrowLeft /></el-icon> 返回商品列表</button>

    <div v-if="product" class="body ui-card">
      <div class="gallery">
        <div class="main-wrap">
          <img class="main" :src="mainImg" :alt="product.name" />
          <span class="verified-badge main-badge"><el-icon><CircleCheck /></el-icon> 平台审核通过</span>
        </div>
        <div class="thumbs">
          <img
            v-for="(img, i) in product.images"
            :key="i"
            :src="img"
            :class="{ active: mainImg === img }"
            @click="mainImg = img"
          />
        </div>
      </div>

      <div class="info">
        <p class="shop-line"><el-icon><Shop /></el-icon> {{ product.shopName || '平台自营' }} · 已审核商家</p>
        <h1 class="name">{{ product.name }}</h1>

        <div class="price-box">
          <span class="pb-label">平台优惠价</span>
          <span class="price">¥ {{ Number(product.price).toFixed(2) }}</span>
        </div>

        <div class="highlights">
          <span class="hl"><el-icon><CircleCheck /></el-icon> 审核可追溯</span>
          <span class="hl"><el-icon><Goods /></el-icon> 商家发货</span>
          <span class="hl"><el-icon><Refresh /></el-icon> 未发货自动退款</span>
        </div>

        <div class="meta">
          <span>分类：{{ product.categoryName || '—' }}</span>
          <span v-if="product.sold">已售：{{ product.sold }}</span>
          <span v-if="product.rating"><el-icon class="r-star"><Star /></el-icon>{{ product.rating }}</span>
        </div>

        <div v-if="product.tags && product.tags.length" class="tags">
          <span v-for="t in product.tags" :key="t" class="tag">{{ t }}</span>
        </div>

        <div class="spec">
          <span class="spec-label">选择规格</span>
          <div class="spec-opts">
            <button
              v-for="s in specOptions"
              :key="s"
              class="spec-opt"
              :class="{ active: spec === s }"
              @click="spec = s"
            >{{ s }}</button>
          </div>
        </div>

        <div class="qty">
          <span class="qty-label">数量</span>
          <el-input-number v-model="quantity" :min="1" :max="99" />
        </div>

        <div class="desc">
          <div class="desc-title">商品描述</div>
          <p>{{ product.description }}</p>
        </div>

        <div class="actions">
          <el-button size="large" @click="addToCart">加入购物车</el-button>
          <el-button type="primary" size="large" @click="buyNow">立即购买</el-button>
          <el-button size="large" plain @click="supportVisible = true">联系客服</el-button>
        </div>
      </div>
    </div>

    <SupportDialog v-model="supportVisible" :related-product-id="product && product.id" />
    <AddressDialog v-model="addressVisible" @submit="onAddressSaved" />
  </div>
</template>

<style scoped>
.detail {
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
  margin-bottom: 14px;
  padding: 4px 0;
}
.back:hover {
  color: var(--brand);
}
.back .el-icon {
  font-size: 16px;
}
.body {
  display: grid;
  grid-template-columns: 420px 1fr;
  gap: 36px;
  padding: 28px;
}
.gallery {
  width: 420px;
}
.main-wrap {
  position: relative;
}
.main {
  width: 100%;
  height: 420px;
  object-fit: cover;
  border-radius: 16px;
  border: 1px solid var(--border);
}
.main-badge {
  position: absolute;
  left: 14px;
  top: 14px;
}
.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 12px;
}
.thumbs img {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 10px;
  border: 2px solid transparent;
  cursor: pointer;
}
.thumbs img.active {
  border-color: var(--brand);
}
.info {
  min-width: 0;
}
.shop-line {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0 0 8px;
}
.shop-line .el-icon {
  font-size: 14px;
}
.name {
  font-size: 26px;
  font-weight: 800;
  color: #0f172a;
  margin: 0 0 18px;
  letter-spacing: -0.01em;
}
.price-box {
  background: #fef2f2;
  border-radius: 14px;
  padding: 18px 20px;
}
.pb-label {
  font-size: 13px;
  color: #ef4444;
}
.price {
  display: block;
  margin-top: 4px;
  font-size: 32px;
  font-weight: 800;
  color: #ef4444;
}
.highlights {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin: 18px 0;
  padding: 14px 0;
  border-top: 1px solid #f1f5f9;
  border-bottom: 1px solid #f1f5f9;
  font-size: 13px;
}
.hl {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #334155;
}
.hl .el-icon {
  color: #10b981;
  font-size: 15px;
}
.meta {
  display: flex;
  gap: 22px;
  color: var(--text-secondary);
  font-size: 14px;
  margin-bottom: 14px;
  align-items: center;
}
.meta .r-star {
  color: #f59e0b;
}
.tags {
  display: flex;
  gap: 6px;
  margin-bottom: 18px;
  flex-wrap: wrap;
}
.tag {
  font-size: 12px;
  color: var(--brand);
  border: 1px solid #c7d6f5;
  background: var(--brand-light);
  border-radius: 5px;
  padding: 2px 8px;
}
.spec {
  margin-bottom: 18px;
}
.spec-label {
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}
.spec-opts {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}
.spec-opt {
  border: 2px solid var(--border);
  background: #fff;
  color: #475569;
  font-size: 14px;
  padding: 8px 18px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}
.spec-opt:hover {
  border-color: #c7d6f5;
}
.spec-opt.active {
  border-color: var(--brand);
  background: var(--brand-light);
  color: var(--brand);
}
.qty {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 18px;
}
.qty-label {
  font-size: 14px;
  font-weight: 600;
  color: #334155;
}
.desc {
  border-top: 1px solid var(--border);
  padding-top: 16px;
}
.desc-title {
  font-weight: 700;
  margin-bottom: 8px;
  color: #0f172a;
}
.desc p {
  color: #475569;
  line-height: 1.85;
  margin: 0;
}
.actions {
  margin-top: 26px;
  display: flex;
  gap: 12px;
}
.actions .el-button {
  padding: 0 28px;
}

@media (max-width: 880px) {
  .body {
    grid-template-columns: 1fr;
  }
  .gallery,
  .main {
    width: 100%;
  }
}
</style>
