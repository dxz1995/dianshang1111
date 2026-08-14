<script setup>
/**
 * 用户端首页 —— 商品浏览（文档 4.3.1）。
 * 视觉对齐「集市优选」原型：深色 Hero + 四宫格保障卡 + 品类磁贴 + 精选商品流。
 */
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { listProducts, getCategories } from '../../api/product'
import { PRODUCT_STATUS } from '../../utils/constants'
import ProductCard from '../../components/ProductCard.vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { CircleCheck, Goods, Refresh, Service, Shop } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(12)
const sort = ref('')
const categories = ref([])
const activeCat = ref('')

const categoryId = computed(() => route.query.categoryId ? Number(route.query.categoryId) : '')
const keyword = computed(() => route.query.keyword || '')
const heroProduct = computed(() => list.value[0] || null)

const categoryTiles = [
  { emoji: '☕', name: '美食与饮品', sub: '265 件品质好物', kw: '美食' },
  { emoji: '🏠', name: '家居生活', sub: '718 件实用好物', kw: '家居' },
  { emoji: '🎧', name: '数码配件', sub: '384 件科技好物', kw: '数码' },
  { emoji: '🌿', name: '个护香氛', sub: '402 件精选好物', kw: '香氛' }
]

async function loadCategories() {
  try {
    categories.value = await getCategories()
  } catch (e) {
    categories.value = []
  }
}

async function load() {
  loading.value = true
  try {
    const res = await listProducts({
      status: PRODUCT_STATUS.ONLINE,
      categoryId: categoryId.value,
      keyword: keyword.value,
      sort: sort.value,
      page: page.value,
      pageSize: pageSize.value
    })
    list.value = res.list
    total.value = res.total
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

watch([categoryId, keyword, sort, page], () => {
  activeCat.value = categoryId.value
  load()
})
onMounted(() => {
  loadCategories()
  load()
})

function changeSort(s) {
  sort.value = s
  page.value = 1
}
function changePage(p) {
  page.value = p
}
function searchByKeyword(kw) {
  router.push({ path: '/user/search', query: { keyword: kw } })
}
function showLifecycle() {
  ElMessageBox.alert(
    '<div style="line-height:1.9">' +
    '<b>1. 商家提交上架</b>：填写商品信息、库存、价格及售后说明，状态为「待审核」。<br/>' +
    '<b>2. 平台管理员审核</b>：审核描述、类目与合规信息，通过后变为「审核通过」才展示。<br/>' +
    '<b>3. 用户可见并可下单</b>：你看到的「审核通过」标识即代表商品进入可售状态。</div>',
    '一件商品如何来到你的眼前',
    { dangerouslyUseHTMLString: true, confirmButtonText: '我知道了', type: 'info' }
  )
}
</script>

<template>
  <div class="home page-container">
    <!-- Hero -->
    <section class="hero">
      <div class="hero-left">
        <span class="brand-pill"><el-icon><CircleCheck /></el-icon> 已审核商品 · 正品与售后保障</span>
        <h1>把可信赖的好物，放进每一次日常选择</h1>
        <p>从商家上架、平台审核到订单履约，我们为你筛选每一个可见商品。搜索心仪好物，安心完成下单。</p>
        <div class="hero-cta">
          <button class="cta-primary" @click="router.push('/user/search')">开始选购</button>
          <button class="cta-ghost" @click="showLifecycle">了解商品审核</button>
        </div>
        <div class="hero-stats">
          <div><strong>3,280+</strong><span>在售审核商品</span></div>
          <div><strong>98.6%</strong><span>订单满意度</span></div>
          <div><strong>48 小时</strong><span>发货保障节点</span></div>
        </div>
      </div>
      <div class="hero-right">
        <div class="float-card" v-if="heroProduct">
          <div class="fc-top">
            <span class="verified-badge"><el-icon><CircleCheck /></el-icon> 平台审核通过</span>
            <span class="fc-tag">精选好物</span>
          </div>
          <div class="fc-img">
            <img v-if="heroProduct.images && heroProduct.images[0]" :src="heroProduct.images[0]" :alt="heroProduct.name" />
            <div v-else class="fc-fallback">{{ (heroProduct.name || '商').slice(0, 2) }}</div>
          </div>
          <div class="fc-bottom">
            <div>
              <p class="fc-name">{{ heroProduct.name }}</p>
              <p class="fc-sub"><el-icon><Shop /></el-icon>{{ heroProduct.shopName || '平台' }} · 7天无理由</p>
            </div>
            <strong class="fc-price">¥ {{ Number(heroProduct.price || 0).toFixed(2) }}</strong>
          </div>
        </div>
        <span class="blob b1"></span>
        <span class="blob b2"></span>
      </div>
    </section>

    <!-- 四宫格保障卡 -->
    <section class="features">
      <div class="feature">
        <span class="f-icon blue"><el-icon><CircleCheck /></el-icon></span>
        <div><p class="f-title">审核后上架</p><p class="f-sub">商品信息可追溯</p></div>
      </div>
      <div class="feature">
        <span class="f-icon green"><el-icon><Goods /></el-icon></span>
        <div><p class="f-title">商家自主履约</p><p class="f-sub">订单进度清晰</p></div>
      </div>
      <div class="feature">
        <span class="f-icon amber"><el-icon><Refresh /></el-icon></span>
        <div><p class="f-title">48小时未发货</p><p class="f-sub">自动退款保障</p></div>
      </div>
      <div class="feature">
        <span class="f-icon violet"><el-icon><Service /></el-icon></span>
        <div><p class="f-title">商品专属客服</p><p class="f-sub">问题及时协助</p></div>
      </div>
    </section>

    <!-- 品类磁贴 -->
    <div class="section-head">
      <div>
        <p class="eyebrow">发现灵感</p>
        <h2>从品类开始，找到适合你的生活好物</h2>
        <p class="sub">所有商品均已通过平台审核后展示</p>
      </div>
      <span class="more" @click="router.push('/user/search')">查看全部商品 →</span>
    </div>
    <section class="cats">
      <button v-for="c in categoryTiles" :key="c.name" class="cat-tile" @click="searchByKeyword(c.kw)">
        <div class="emoji">{{ c.emoji }}</div>
        <div class="ct-body">
          <p class="ct-name">{{ c.name }}</p>
          <p class="ct-sub">{{ c.sub }}</p>
        </div>
      </button>
    </section>

    <!-- 精选商品流 -->
    <div class="section-head">
      <div>
        <p class="eyebrow">本周推荐</p>
        <h2>值得放进购物车的精选</h2>
      </div>
      <span class="more">审核状态：已上架</span>
    </div>

    <div class="filter-bar">
      <div class="cats-row">
        <span :class="{ active: !activeCat }" @click="activeCat=''; page=1">全部</span>
        <span
          v-for="c in categories"
          :key="c.id"
          :class="{ active: String(activeCat) === String(c.id) }"
          @click="activeCat = c.id; page = 1"
        >{{ c.name }}</span>
      </div>
      <div class="sorts">
        <span :class="{ active: sort === '' }" @click="changeSort('')">综合</span>
        <span :class="{ active: sort === 'price_asc' }" @click="changeSort('price_asc')">价格↑</span>
        <span :class="{ active: sort === 'price_desc' }" @click="changeSort('price_desc')">价格↓</span>
      </div>
    </div>

    <div v-if="keyword" class="kw-tip">搜索 “{{ keyword }}” 的结果：共 {{ total }} 件</div>

    <div v-loading="loading" class="grid">
      <ProductCard v-for="p in list" :key="p.id" :product="p" />
      <el-empty v-if="!loading && list.length === 0" description="暂无商品" />
    </div>

    <el-pagination
      v-if="total > pageSize"
      class="pager"
      layout="prev, pager, next"
      :total="total"
      :page-size="pageSize"
      :current-page="page"
      @current-change="changePage"
      background
    />
  </div>
</template>

<style scoped>
.home {
  min-height: 400px;
}

/* Hero */
.hero {
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  overflow: hidden;
  border-radius: var(--radius-lg);
  background: #0f172a;
  min-height: 360px;
}
.hero-left {
  padding: 40px 36px;
  color: #fff;
}
.hero-left h1 {
  margin: 18px 0 0;
  font-size: 34px;
  line-height: 1.25;
  font-weight: 800;
  letter-spacing: -0.01em;
  max-width: 520px;
}
.hero-left p {
  margin: 16px 0 0;
  color: #cbd5e1;
  font-size: 15px;
  line-height: 1.7;
  max-width: 460px;
}
.hero-cta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 28px;
}
.cta-primary {
  border: none;
  background: var(--brand);
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  padding: 12px 22px;
  border-radius: 10px;
  cursor: pointer;
  box-shadow: 0 10px 24px rgba(37, 99, 235, 0.4);
  transition: background 0.2s;
}
.cta-primary:hover {
  background: var(--brand-2);
}
.cta-ghost {
  border: 1px solid #475569;
  background: transparent;
  color: #f1f5f9;
  font-size: 14px;
  font-weight: 600;
  padding: 12px 22px;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.2s;
}
.cta-ghost:hover {
  background: #1e293b;
}
.hero-stats {
  display: flex;
  gap: 36px;
  margin-top: 40px;
  padding-top: 22px;
  border-top: 1px solid #334155;
}
.hero-stats strong {
  display: block;
  font-size: 22px;
  color: #fff;
}
.hero-stats span {
  font-size: 13px;
  color: #94a3b8;
}
.hero-right {
  position: relative;
  background: linear-gradient(135deg, #dbeafe 0%, #f1f5f9 50%, #fef3c7 100%);
  min-height: 320px;
  overflow: hidden;
}
.float-card {
  position: relative;
  z-index: 2;
  margin: 56px auto 0;
  max-width: 300px;
  background: #fff;
  border-radius: 16px;
  padding: 14px;
  box-shadow: 0 20px 50px rgba(15, 23, 42, 0.18);
}
.fc-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 11px;
  color: #10b981;
}
.fc-tag {
  color: var(--text-secondary);
}
.fc-img {
  margin-top: 10px;
  height: 170px;
  border-radius: 12px;
  background: #f1f5f9;
  overflow: hidden;
}
.fc-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.fc-fallback {
  width: 100%;
  height: 100%;
  display: grid;
  place-items: center;
  font-size: 40px;
  font-weight: 800;
  color: #fff;
  background: linear-gradient(135deg, var(--brand), var(--brand-2));
}
.fc-bottom {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-top: 14px;
}
.fc-name {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  color: #0f172a;
}
.fc-sub {
  display: flex;
  align-items: center;
  gap: 3px;
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--text-secondary);
}
.fc-sub .el-icon {
  font-size: 13px;
}
.fc-price {
  font-size: 18px;
  color: #ef4444;
}
.blob {
  position: absolute;
  border-radius: 999px;
  filter: blur(4px);
}
.blob.b1 {
  width: 180px;
  height: 180px;
  right: -40px;
  top: -36px;
  background: rgba(96, 165, 250, 0.45);
}
.blob.b2 {
  width: 140px;
  height: 140px;
  bottom: 16px;
  left: 8px;
  background: rgba(251, 191, 36, 0.5);
}

/* 四宫格 */
.features {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-top: 28px;
}
.feature {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: var(--radius);
  padding: 16px;
  box-shadow: var(--shadow-card);
}
.f-icon {
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  flex-shrink: 0;
}
.f-icon .el-icon {
  font-size: 22px;
}
.f-icon.blue { background: #eff6ff; color: #2563eb; }
.f-icon.green { background: #ecfdf5; color: #10b981; }
.f-icon.amber { background: #fffbeb; color: #f59e0b; }
.f-icon.violet { background: #f5f3ff; color: #8b5cf6; }
.f-title {
  margin: 0;
  font-size: 14px;
  font-weight: 700;
  color: #0f172a;
}
.f-sub {
  margin: 2px 0 0;
  font-size: 12px;
  color: var(--text-secondary);
}

/* 品类磁贴 */
.cats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.cat-tile {
  display: flex;
  align-items: center;
  gap: 14px;
  text-align: left;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: var(--radius);
  padding: 16px;
  cursor: pointer;
  transition: box-shadow 0.2s, transform 0.2s, border-color 0.2s;
}
.cat-tile:hover {
  box-shadow: var(--shadow-hover);
  transform: translateY(-3px);
  border-color: #c7d6f5;
}
.emoji {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: #f8fafc;
  font-size: 28px;
  flex-shrink: 0;
}
.ct-name {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  color: #0f172a;
}
.ct-sub {
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--text-secondary);
}

/* 商品流筛选 */
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  padding: 10px 16px;
  border-radius: var(--radius);
  margin-bottom: 14px;
  flex-wrap: wrap;
  gap: 10px;
  border: 1px solid var(--border);
}
.cats-row,
.sorts {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.cats-row span,
.sorts span {
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
  padding: 5px 14px;
  border-radius: 999px;
  transition: all 0.2s;
}
.cats-row span:hover,
.sorts span:hover {
  color: var(--brand);
  background: var(--brand-light);
}
.cats-row span.active,
.sorts span.active {
  color: #fff;
  background: var(--brand);
}
.kw-tip {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 10px;
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}
.pager {
  margin-top: 24px;
  justify-content: center;
}

@media (max-width: 900px) {
  .hero {
    grid-template-columns: 1fr;
  }
  .hero-right {
    display: none;
  }
  .features,
  .cats {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
