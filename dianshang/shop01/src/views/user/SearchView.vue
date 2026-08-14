<script setup>
/**
 * 搜索结果页 —— 文档 4.3.2（按名称/标签/店铺/类型检索 + 排序）。
 * 视觉对齐「集市优选」原型：搜索卡 + 左侧筛选栏 + 排序 + 商品流。
 */
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { listProducts, getCategories } from '../../api/product'
import { PRODUCT_STATUS } from '../../utils/constants'
import { Search } from '@element-plus/icons-vue'
import ProductCard from '../../components/ProductCard.vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(12)
const sort = ref('')
const keyword = ref(route.query.keyword || '')
const categories = ref([])
const activeCat = ref('')
const onlyVerified = ref(true)
const priceMin = ref('')
const priceMax = ref('')

const routeKeyword = computed(() => route.query.keyword || '')
const hotWords = ['降噪耳机', '咖啡杯', '桌面收纳', '保温杯', '机械键盘']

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
      keyword: keyword.value,
      categoryId: activeCat.value,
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

function doSearch() {
  page.value = 1
  router.replace({ path: '/user/search', query: { keyword: keyword.value } })
  load()
}

watch([() => route.query.keyword, activeCat, sort, page], () => {
  if (route.query.keyword !== undefined) keyword.value = route.query.keyword
  load()
})
onMounted(() => {
  loadCategories()
  load()
})
</script>

<template>
  <div class="search-page page-container">
    <!-- 搜索卡 -->
    <section class="search-card ui-card">
      <p class="eyebrow">商品检索</p>
      <h1 class="title">找到经过审核的好商品</h1>
      <div class="search-row">
        <el-icon class="s-icon"><Search /></el-icon>
        <input
          v-model="keyword"
          class="s-input"
          placeholder="搜索商品名称、店铺或标签"
          @keyup.enter="doSearch"
        />
        <button class="s-btn" @click="doSearch">搜索</button>
      </div>
      <div class="hot">
        <span class="hot-label">热门搜索：</span>
        <button v-for="w in hotWords" :key="w" class="hot-word" @click="keyword = w; doSearch()">{{ w }}</button>
      </div>
    </section>

    <div class="layout">
      <!-- 左侧筛选 -->
      <aside class="filters ui-card">
        <h2 class="f-head">筛选条件</h2>
        <div class="f-block">
          <p class="f-label">商品状态</p>
          <label class="f-check">
            <input type="checkbox" v-model="onlyVerified" />
            <span>仅看审核通过商品</span>
          </label>
        </div>
        <div class="f-block">
          <p class="f-label">价格区间</p>
          <div class="price-range">
            <input v-model="priceMin" class="pr-input" placeholder="最低" />
            <span class="pr-sep">—</span>
            <input v-model="priceMax" class="pr-input" placeholder="最高" />
          </div>
        </div>
        <div class="f-block">
          <p class="f-label">品类</p>
          <div class="cat-checks">
            <label v-for="c in categories" :key="c.id" class="f-check">
              <input type="radio" name="cat" :value="c.id" v-model="activeCat" @change="page = 1" />
              <span>{{ c.name }}</span>
            </label>
            <label class="f-check" v-if="categories.length">
              <input type="radio" name="cat" value="" v-model="activeCat" @change="page = 1" />
              <span>全部品类</span>
            </label>
          </div>
        </div>
      </aside>

      <!-- 结果 -->
      <div class="results">
        <div class="result-bar">
          <p class="result-count">
            为你找到 <strong>{{ total }}</strong> 件审核通过的商品
          </p>
          <el-select v-model="sort" size="default" class="sort-select" @change="page = 1">
            <el-option label="综合排序" value="" />
            <el-option label="销量优先" value="sold_desc" />
            <el-option label="价格从低到高" value="price_asc" />
            <el-option label="价格从高到低" value="price_desc" />
          </el-select>
        </div>

        <div v-loading="loading" class="grid">
          <ProductCard v-for="p in list" :key="p.id" :product="p" />
          <el-empty v-if="!loading && list.length === 0" description="没有找到相关商品" />
        </div>

        <el-pagination
          v-if="total > pageSize"
          class="pager"
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="page"
          @current-change="page = $event"
          background
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.search-card {
  padding: 24px;
}
.eyebrow {
  font-size: 13px;
  font-weight: 600;
  color: var(--brand);
  margin: 0;
}
.title {
  margin: 4px 0 16px;
  font-size: 22px;
  font-weight: 800;
  color: #0f172a;
}
.search-row {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #fff;
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 0 8px 0 16px;
  height: 50px;
  transition: border-color 0.2s, box-shadow 0.2s;
}
.search-row:focus-within {
  border-color: var(--brand);
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.12);
}
.s-icon {
  color: #94a3b8;
  font-size: 20px;
}
.s-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 15px;
  background: transparent;
}
.s-btn {
  border: none;
  background: var(--brand);
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  padding: 10px 24px;
  border-radius: 10px;
  cursor: pointer;
  transition: background 0.2s;
}
.s-btn:hover {
  background: var(--brand-2);
}
.hot {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 14px;
  font-size: 13px;
}
.hot-label {
  color: var(--text-secondary);
}
.hot-word {
  border: none;
  background: #f1f5f9;
  color: #475569;
  padding: 5px 12px;
  border-radius: 999px;
  cursor: pointer;
  transition: all 0.2s;
}
.hot-word:hover {
  background: var(--brand-light);
  color: var(--brand);
}

.layout {
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 20px;
  margin-top: 20px;
  align-items: start;
}
.filters {
  padding: 20px;
}
.f-head {
  margin: 0 0 8px;
  font-size: 15px;
  font-weight: 700;
  color: #0f172a;
}
.f-block {
  padding: 14px 0;
  border-top: 1px solid #f1f5f9;
}
.f-label {
  margin: 0 0 10px;
  font-size: 13px;
  font-weight: 600;
  color: #334155;
}
.f-check {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #475569;
  margin-bottom: 8px;
  cursor: pointer;
}
.f-check input {
  accent-color: var(--brand);
}
.price-range {
  display: flex;
  align-items: center;
  gap: 6px;
}
.pr-input {
  width: 78px;
  border: 1px solid var(--border);
  border-radius: 8px;
  padding: 7px 8px;
  font-size: 12px;
  outline: none;
}
.pr-input:focus {
  border-color: var(--brand);
}
.pr-sep {
  color: #cbd5e1;
}
.cat-checks {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.result-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.result-count {
  font-size: 14px;
  color: #475569;
}
.result-count strong {
  color: #0f172a;
}
.sort-select {
  width: 150px;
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

@media (max-width: 860px) {
  .layout {
    grid-template-columns: 1fr;
  }
}
</style>
