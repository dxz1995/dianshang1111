<script setup>
/**
 * 商品卡片 —— 用户端首页 / 搜索结果复用（集市优选风格）。
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Shop, Star } from '@element-plus/icons-vue'

const props = defineProps({
  product: { type: Object, required: true }
})
const router = useRouter()
const imgError = ref(false)

function goDetail() {
  router.push(`/user/product/${props.product.id}`)
}
</script>

<template>
  <article class="product-card" @click="goDetail">
    <div class="img-wrap">
      <img
        v-if="!imgError"
        :src="(product.images && product.images[0]) || ''"
        :alt="product.name"
        @error="imgError = true"
      />
      <div v-else class="img-fallback">{{ (product.name || '商').slice(0, 2) }}</div>
      <span class="verified-badge badge"><el-icon><Star /></el-icon>审核通过</span>
    </div>
    <div class="info">
      <div class="meta">
        <span class="shop"><el-icon><Shop /></el-icon>{{ product.shopName || '平台' }}</span>
        <span v-if="product.sold" class="sold">已售 {{ product.sold }}</span>
      </div>
      <h3 class="name" :title="product.name">{{ product.name }}</h3>
      <div v-if="product.rating" class="rating">
        <el-icon class="star"><Star /></el-icon>
        <span>{{ product.rating }}</span>
        <span v-if="product.ratingCount" class="rc">({{ product.ratingCount }})</span>
      </div>
      <div v-if="product.tags && product.tags.length" class="tags">
        <span v-for="t in product.tags.slice(0, 2)" :key="t" class="tag">{{ t }}</span>
      </div>
      <div class="bottom">
        <span class="price">¥{{ Number(product.price || 0).toFixed(2) }}</span>
        <button class="view-btn" @click.stop="goDetail">查看</button>
      </div>
    </div>
  </article>
</template>

<style scoped>
.product-card {
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: box-shadow 0.25s, transform 0.25s, border-color 0.25s;
}
.product-card:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-4px);
  border-color: #c7d6f5;
}
.img-wrap {
  position: relative;
  width: 100%;
  padding-top: 100%;
  background: #f1f5f9;
}
.img-wrap img,
.img-fallback {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.img-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 34px;
  font-weight: 700;
  color: #fff;
  background: linear-gradient(135deg, var(--brand), var(--brand-2));
}
.badge {
  position: absolute;
  left: 10px;
  top: 10px;
}
.badge .el-icon {
  font-size: 12px;
}
.info {
  padding: 12px 14px 14px;
}
.meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-secondary);
}
.shop {
  display: flex;
  align-items: center;
  gap: 3px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.shop .el-icon {
  font-size: 13px;
}
.name {
  margin: 6px 0 0;
  font-size: 14px;
  line-height: 20px;
  font-weight: 600;
  color: #0f172a;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.rating {
  display: flex;
  align-items: center;
  gap: 3px;
  margin-top: 4px;
  font-size: 12px;
  color: #f59e0b;
  font-weight: 600;
}
.rating .star {
  font-size: 13px;
}
.rating .rc {
  color: var(--text-secondary);
  font-weight: 400;
}
.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin-top: 6px;
}
.tag {
  font-size: 11px;
  color: var(--brand);
  border: 1px solid #c7d6f5;
  background: var(--brand-light);
  border-radius: 4px;
  padding: 0 5px;
  line-height: 16px;
}
.bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
}
.price {
  font-size: 19px;
}
.view-btn {
  border: none;
  background: var(--brand);
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  padding: 6px 14px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
}
.view-btn:hover {
  background: var(--brand-2);
}
</style>
