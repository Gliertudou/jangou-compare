<script setup lang="ts">
/**
 * 商品卡片：图片 + 名称 + 价格 + 最低比价信息
 */
import type { Product } from '@/types'
import { money } from '@/utils/format'
import { useRouter } from 'vue-router'

const props = defineProps<{ product: Product }>()
const router = useRouter()

function goDetail() {
  router.push(`/product/${props.product.id}`)
}
</script>

<template>
  <div class="product-card" @click="goDetail">
    <div class="img-wrap">
      <img :src="product.image || ''" :alt="product.name" loading="lazy" />
      <span v-if="product.platformCount" class="tag-compare">{{ product.platformCount }} 平台比价</span>
    </div>
    <div class="info">
      <div class="name" :title="product.name">{{ product.name }}</div>
      <div class="desc" v-if="product.description">{{ product.description }}</div>
      <div class="price-row">
        <div>
          <div class="price"><span class="symbol">¥</span>{{ Number(product.price).toFixed(2) }}</div>
          <div v-if="product.lowestFinalPrice" class="lowest">
            最低到手 <b>{{ money(product.lowestFinalPrice) }}</b>
            <em v-if="product.lowestPlatformName">{{ product.lowestPlatformName }}</em>
          </div>
        </div>
        <el-button type="primary" size="small" round>查看详情</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.product-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.img-wrap {
  position: relative;
  aspect-ratio: 1;
  background: #f7f8fa;
}

.img-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.tag-compare {
  position: absolute;
  top: 10px;
  left: 10px;
  background: rgba(37, 99, 235, 0.9);
  color: #fff;
  font-size: 12px;
  padding: 2px 10px;
  border-radius: 20px;
}

.info {
  padding: 12px 14px 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2329;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 2.8em;
}

.desc {
  font-size: 12px;
  color: #86909c;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.price-row {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-top: auto;
}

.price {
  color: #e1251b;
  font-size: 20px;
  font-weight: 700;
}

.symbol {
  font-size: 13px;
}

.lowest {
  font-size: 12px;
  color: #86909c;
  margin-top: 2px;
}

.lowest b {
  color: #e1251b;
  font-weight: 600;
}

.lowest em {
  font-style: normal;
  color: #2563eb;
  margin-left: 4px;
}
</style>
