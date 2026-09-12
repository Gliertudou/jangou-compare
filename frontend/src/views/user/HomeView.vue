<script setup lang="ts">
/**
 * 首页：分类筛选 + 关键词搜索 + 商品分页列表
 */
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getProducts, getCategories } from '@/api/product'
import type { Category, Product } from '@/types'
import ProductCard from '@/components/ProductCard.vue'

const route = useRoute()

const categories = ref<Category[]>([])
const products = ref<Product[]>([])
const total = ref(0)
const loading = ref(false)

const query = ref({
  page: 1,
  size: 12,
  categoryId: null as number | null,
  keyword: route.query.keyword as string || '',
})
const searchInput = ref(query.value.keyword)

async function loadCategories() {
  categories.value = await getCategories()
}

async function loadProducts() {
  loading.value = true
  try {
    const data = await getProducts(query.value)
    products.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function selectCategory(id: number | null) {
  query.value.categoryId = id
  query.value.page = 1
}

function handleSearch() {
  query.value.keyword = searchInput.value
  query.value.page = 1
}

watch(query, loadProducts, { deep: true })

onMounted(() => {
  loadCategories()
  loadProducts()
})
</script>

<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="app-card search-bar">
      <el-input
        v-model="searchInput"
        placeholder="搜索商品，如 iPhone、跑步鞋、精华……"
        size="large"
        clearable
        class="search-input"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      >
        <template #append>
          <el-button :icon="'Search'" @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>

    <!-- 分类筛选 -->
    <div class="app-card category-bar">
      <span class="cat-label">分类</span>
      <div class="cat-list">
        <span
          class="cat-item"
          :class="{ active: query.categoryId === null }"
          @click="selectCategory(null)"
        >全部</span>
        <span
          v-for="c in categories"
          :key="c.id"
          class="cat-item"
          :class="{ active: query.categoryId === c.id }"
          @click="selectCategory(c.id)"
        >
          {{ c.icon }} {{ c.name }}
        </span>
      </div>
    </div>

    <!-- 商品列表 -->
    <div v-loading="loading" class="product-grid">
      <ProductCard v-for="p in products" :key="p.id" :product="p" />
      <el-empty v-if="!loading && products.length === 0" description="暂无相关商品" class="empty" />
    </div>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.page"
        :page-size="query.size"
        :total="total"
        layout="prev, pager, next, total"
        background
      />
    </div>
  </div>
</template>

<style scoped>
.search-bar {
  margin-bottom: 16px;
}

.search-input {
  max-width: 640px;
}

.category-bar {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  overflow-x: auto;
}

.cat-label {
  color: #86909c;
  font-size: 14px;
  flex-shrink: 0;
}

.cat-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.cat-item {
  padding: 5px 16px;
  border-radius: 20px;
  font-size: 14px;
  color: #4e5969;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.cat-item:hover {
  color: #2563eb;
  background: #f0f5ff;
}

.cat-item.active {
  color: #fff;
  background: #2563eb;
  font-weight: 600;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  min-height: 300px;
}

.empty {
  grid-column: 1 / -1;
}

@media (max-width: 1024px) {
  .product-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }
}
</style>
