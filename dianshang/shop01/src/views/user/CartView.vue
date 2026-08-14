<script setup>
/**
 * 购物车 —— 本地购物车结算（文档 5.2.4 user_carts）。
 */
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { createOrder } from '../../api/order'
import { getDefaultAddress, createAddress } from '../../api/address'
import { Delete, ShoppingCart, MapLocation } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AddressDialog from '../../components/AddressDialog.vue'

const router = useRouter()
const store = useStore()

const items = computed(() => store.state.cart.items)
const totalPrice = computed(() => store.getters['cart/totalPrice'])
const defaultAddr = ref(null)
const addressVisible = ref(false)
const checkoutLoading = ref(false)

onMounted(async () => {
  try { defaultAddr.value = await getDefaultAddress() } catch (e) { /* */ }
})

function changeQty(item, q) {
  store.commit('cart/SET_QUANTITY', { productId: item.productId, quantity: q })
}
function removeItem(item) {
  store.commit('cart/REMOVE_ITEM', item.productId)
}
async function checkout() {
  if (!items.value.length) return
  if (!defaultAddr.value) {
    addressVisible.value = true
    return
  }
  try {
    await ElMessageBox.confirm(`确认结算 ${items.value.length} 件商品，合计 ¥${totalPrice.value.toFixed(2)}？`, '结算', {
      confirmButtonText: '确认下单',
      cancelButtonText: '再看看'
    })
  } catch (e) {
    return
  }
  checkoutLoading.value = true
  try {
    for (const it of items.value) {
      await createOrder({ productId: it.productId, quantity: it.quantity, addressId: defaultAddr.value.id })
    }
    store.commit('cart/CLEAR')
    ElMessage.success('下单成功，已进入待发货')
    router.push('/user/orders')
  } catch (e) {
    ElMessage.error(e.message || '结算失败')
  } finally {
    checkoutLoading.value = false
  }
}

async function onAddressSaved(form) {
  try {
    const addr = await createAddress({ ...form, isDefault: true })
    defaultAddr.value = addr
    addressVisible.value = false
    checkout()
  } catch (e) {
    ElMessage.error(e.message || '地址保存失败')
  }
}
</script>

<template>
  <div class="cart page-container">
    <div class="ui-card cart-card">
      <div class="card-head">
        <el-icon><ShoppingCart /></el-icon>
        <span>我的购物车</span>
      </div>

      <el-empty v-if="!items.length" description="购物车还是空的，去逛逛吧~">
        <el-button type="primary" @click="router.push('/user')">去购物</el-button>
      </el-empty>

      <template v-else>
        <div v-for="it in items" :key="it.productId" class="cart-item">
          <img :src="it.image" class="ci-img" />
          <div class="ci-info">
            <div class="ci-name">{{ it.name }}</div>
            <div class="ci-shop">{{ it.shopName }}</div>
          </div>
          <div class="ci-price price">¥{{ Number(it.price).toFixed(2) }}</div>
          <el-input-number :model-value="it.quantity" :min="1" :max="99" size="small" @update:model-value="(q) => changeQty(it, q)" />
          <div class="ci-sub price">¥{{ (it.price * it.quantity).toFixed(2) }}</div>
          <el-button :icon="Delete" text type="danger" @click="removeItem(it)" />
        </div>

        <div class="footer">
          <div class="total">合计：<span class="price">¥{{ totalPrice.toFixed(2) }}</span></div>
          <el-button type="primary" size="large" @click="checkout">结算</el-button>
        </div>
      </template>
    </div>
    <AddressDialog v-model="addressVisible" @submit="onAddressSaved" />
  </div>
</template>

<style scoped>
.cart-card {
  padding: 22px 24px 26px;
}
.card-head {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 800;
  color: #0f172a;
  margin-bottom: 8px;
}
.card-head .el-icon {
  color: var(--brand);
  font-size: 22px;
}
.cart-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #f1f5f9;
}
.ci-img {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 12px;
  border: 1px solid var(--border);
  flex-shrink: 0;
}
.ci-info {
  flex: 1;
  min-width: 0;
}
.ci-name {
  font-size: 15px;
  font-weight: 600;
  color: #0f172a;
}
.ci-shop {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 6px;
}
.ci-price {
  width: 96px;
  text-align: right;
  font-size: 15px;
}
.ci-sub {
  width: 96px;
  text-align: right;
  font-size: 16px;
}
.footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 24px;
  padding-top: 20px;
}
.total {
  font-size: 15px;
  color: #475569;
}
.total .price {
  font-size: 24px;
}
@media (max-width: 640px) {
  .ci-price,
  .ci-sub {
    width: auto;
  }
  .cart-item {
    flex-wrap: wrap;
  }
}
</style>
