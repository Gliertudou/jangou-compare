<script setup lang="ts">
/**
 * 商品管理：筛选 + 新增/编辑/删除 + 上下架
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminGetProducts, adminCreateProduct, adminUpdateProduct, adminDeleteProduct,
  adminGetCategories,
} from '@/api/admin'
import { money } from '@/utils/format'
import type { Category, Product } from '@/types'

const products = ref<Product[]>([])
const categories = ref<Category[]>([])
const total = ref(0)
const loading = ref(true)

const query = ref({
  page: 1,
  size: 10,
  categoryId: null as number | null,
  keyword: '',
  status: null as number | null,
})

async function load() {
  loading.value = true
  try {
    const data = await adminGetProducts(query.value)
    products.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.value.page = 1
  load()
}

/* ---- 新增/编辑 ---- */
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  name: '',
  categoryId: null as number | null,
  image: '',
  description: '',
  price: null as number | null,
  stock: null as number | null,
  status: 1,
})

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', categoryId: null, image: '', description: '', price: null, stock: null, status: 1 })
  dialogVisible.value = true
}

function openEdit(p: Product) {
  editingId.value = p.id
  Object.assign(form, {
    name: p.name,
    categoryId: p.categoryId,
    image: p.image || '',
    description: p.description || '',
    price: p.price,
    stock: p.stock,
    status: p.status,
  })
  dialogVisible.value = true
}

async function submit() {
  if (!form.name || !form.categoryId || form.price === null || form.stock === null) {
    ElMessage.warning('请完整填写商品信息')
    return
  }
  const data = {
    name: form.name,
    categoryId: form.categoryId,
    image: form.image || undefined,
    description: form.description || undefined,
    price: form.price,
    stock: form.stock,
    status: form.status,
  }
  if (editingId.value) {
    await adminUpdateProduct(editingId.value, data)
    ElMessage.success('更新成功')
  } else {
    await adminCreateProduct(data)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  load()
}

async function handleDelete(p: Product) {
  await ElMessageBox.confirm(`确定删除商品「${p.name}」？关联平台价格与历史将一并失效`, '警告', { type: 'warning' })
  await adminDeleteProduct(p.id)
  ElMessage.success('已删除')
  load()
}

async function toggleStatus(p: Product) {
  await adminUpdateProduct(p.id, {
    name: p.name,
    categoryId: p.categoryId,
    image: p.image || undefined,
    description: p.description || undefined,
    price: p.price,
    stock: p.stock,
    status: p.status === 1 ? 0 : 1,
  })
  load()
}

onMounted(async () => {
  categories.value = await adminGetCategories()
  load()
})
</script>

<template>
  <div class="app-card">
    <div class="toolbar">
      <div class="filters">
        <el-input
          v-model="query.keyword"
          placeholder="商品名称"
          clearable
          style="width: 180px"
          @keyup.enter="search"
          @clear="search"
        />
        <el-select
          v-model="query.categoryId"
          placeholder="全部分类"
          clearable
          style="width: 140px"
          @change="search"
        >
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select
          v-model="query.status"
          placeholder="全部状态"
          clearable
          style="width: 120px"
          @change="search"
        >
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
      </div>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>新增商品
      </el-button>
    </div>

    <el-table :data="products" v-loading="loading">
      <el-table-column label="商品" min-width="300">
        <template #default="{ row }">
          <div class="product-cell">
            <img :src="row.image || ''" class="thumb" />
            <span class="p-name">{{ row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="categoryName" label="分类" width="110" />
      <el-table-column label="价格" width="110" align="right">
        <template #default="{ row }">{{ money(row.price) }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="90" align="center" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap">
      <el-pagination
        v-model:current-page="query.page"
        :page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="load"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑商品' : '新增商品'" width="540px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="商品名称" required>
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="分类" required>
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="图片 URL">
          <el-input v-model="form.image" placeholder="https://…" />
        </el-form-item>
        <el-form-item label="价格" required>
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :controls="false" style="width: 180px" />
        </el-form-item>
        <el-form-item label="库存" required>
          <el-input-number v-model="form.stock" :min="0" :controls="false" style="width: 180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0"
            active-text="上架" inactive-text="下架" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.filters {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.thumb {
  width: 44px;
  height: 44px;
  border-radius: 6px;
  object-fit: cover;
  background: #f7f8fa;
  flex-shrink: 0;
}

.p-name {
  font-size: 14px;
}
</style>
