<script setup lang="ts">
/**
 * 商品详情页：基本信息 + 加购/立即购买 + 比价入口
 */
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductDetail, getProductLowest } from '@/api/product'
import { addToCart } from '@/api/cart'
import { createOrder } from '@/api/order'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { money } from '@/utils/format'
import type { Product, PlatformPrice } from '@/types'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const product = ref<Product | null>(null)
const lowest = ref<PlatformPrice | null>(null)
const quantity = ref(1)
const loading = ref(true)

const productId = Number(route.params.id)

async function load() {
  loading.value = true
  try {
    product.value = await getProductDetail(productId)
    lowest.value = await getProductLowest(productId).catch(() => null)
  } finally {
    loading.value = false
  }
}

function requireLogin(): boolean {
  if (!userStore.isLoggedIn) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

async function handleAddCart() {
  if (!requireLogin()) return
  await addToCart(product.value!.id, quantity.value)
  cartStore.refresh()
  ElMessage.success('已加入购物车')
}

async function handleBuyNow() {
  if (!requireLogin()) return
  const orderId = await createOrder({
    items: [{ productId: product.value!.id, quantity: quantity.value }],
    fromCart: false,
  })
  router.push(`/orders/${orderId}`)
}

onMounted(load)
</script>

<template>
  <div class="page-container" v-loading="loading">
    <template v-if="product">
      <div class="app-card detail-card">
        <div class="detail-main">
          <div class="img-wrap">
            <img :src="product.image || ''" :alt="product.name" />
          </div>

          <div class="info">
            <h1 class="name">{{ product.name }}</h1>
            <div class="category-line">
              <el-tag size="small" effect="plain">{{ product.categoryName }}</el-tag>
              <span v-if="product.platformCount" class="compare-count">
                已收录 {{ product.platformCount }} 个平台价格
              </span>
            </div>

            <div class="price-block">
              <div class="price-line">
                <span class="label">本站价</span>
                <span class="price">{{ money(product.price) }}</span>
              </div>
              <div v-if="lowest" class="lowest-line">
                <span class="label">全网最低到手</span>
                <span class="lowest-price">{{ money(lowest.finalPrice) }}</span>
                <el-tag type="danger" size="small" effect="light">{{ lowest.platformName }}</el-tag>
                <el-button type="primary" link @click="router.push(`/compare/${product.id}`)">
                  去比价 →
                </el-button>
              </div>
            </div>

            <div class="desc" v-if="product.description">{{ product.description }}</div>

            <div class="stock-line">
              <span :class="product.stock > 0 ? 'in-stock' : 'out-stock'">
                {{ product.stock > 0 ? `库存 ${product.stock} 件` : '暂无库存' }}
              </span>
            </div>

            <div class="buy-line">
              <el-input-number v-model="quantity" :min="1" :max="Math.max(product.stock, 1)" />
              <el-button size="large" :disabled="product.stock <= 0" @click="handleAddCart">
                加入购物车
              </el-button>
              <el-button size="large" type="primary" :disabled="product.stock <= 0" @click="handleBuyNow">
                立即购买
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="app-card">
        <div class="card-title">商品介绍</div>
        <p class="intro">{{ product.description || '暂无介绍' }}</p>
      </div>
    </template>
    <el-empty v-else-if="!loading" description="商品不存在" />
  </div>
</template>

<style scoped>
.detail-card {
  margin-bottom: 16px;
}

.detail-main {
  display: flex;
  gap: 32px;
}

.img-wrap {
  width: 400px;
  aspect-ratio: 1;
  border-radius: 12px;
  overflow: hidden;
  background: #f7f8fa;
  flex-shrink: 0;
}

.img-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.name {
  font-size: 22px;
  font-weight: 600;
  color: #1f2329;
  line-height: 1.4;
}

.category-line {
  display: flex;
  align-items: center;
  gap: 12px;
}

.compare-count {
  color: #2563eb;
  font-size: 13px;
}

.price-block {
  background: #f7f8fa;
  border-radius: 10px;
  padding: 16px 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.price-line .label,
.lowest-line .label {
  color: #86909c;
  font-size: 13px;
  margin-right: 12px;
}

.price {
  color: #e1251b;
  font-size: 26px;
  font-weight: 700;
}

.lowest-line {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.lowest-price {
  color: #e1251b;
  font-size: 20px;
  font-weight: 700;
}

.desc {
  color: #4e5969;
  font-size: 14px;
  line-height: 1.7;
}

.stock-line {
  font-size: 13px;
}

.in-stock {
  color: #00b578;
}

.out-stock {
  color: #e1251b;
}

.buy-line {
  display: flex;
  gap: 12px;
  margin-top: auto;
  flex-wrap: wrap;
}

.card-title {
  margin-bottom: 12px;
}

.intro {
  color: #4e5969;
  line-height: 1.8;
  font-size: 14px;
}

@media (max-width: 768px) {
  .detail-main {
    flex-direction: column;
  }
  .img-wrap {
    width: 100%;
  }
}
</style>
