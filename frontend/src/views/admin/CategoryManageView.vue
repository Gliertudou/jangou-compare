<script setup lang="ts">
/**
 * 分类管理：列表 + 新增/编辑/删除
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminGetCategories, adminCreateCategory, adminUpdateCategory, adminDeleteCategory } from '@/api/admin'
import type { Category } from '@/types'

const categories = ref<Category[]>([])
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    categories.value = await adminGetCategories()
  } finally {
    loading.value = false
  }
}

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({ name: '', icon: '', sort: 1, status: 1 })

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', icon: '', sort: (categories.value.length + 1) * 10, status: 1 })
  dialogVisible.value = true
}

function openEdit(c: Category) {
  editingId.value = c.id
  Object.assign(form, { name: c.name, icon: c.icon || '', sort: c.sort, status: c.status })
  dialogVisible.value = true
}

async function submit() {
  if (!form.name) {
    ElMessage.warning('请输入分类名称')
    return
  }
  const data = { name: form.name, icon: form.icon || undefined, sort: form.sort, status: form.status }
  if (editingId.value) {
    await adminUpdateCategory(editingId.value, data)
    ElMessage.success('更新成功')
  } else {
    await adminCreateCategory(data)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  load()
}

async function handleDelete(c: Category) {
  await ElMessageBox.confirm(`确定删除分类「${c.name}」？有商品的分类无法删除`, '警告', { type: 'warning' })
  await adminDeleteCategory(c.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<template>
  <div class="app-card">
    <div class="toolbar">
      <span class="tip">共 {{ categories.length }} 个分类</span>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>新增分类
      </el-button>
    </div>

    <el-table :data="categories" v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="图标" width="80" align="center">
        <template #default="{ row }">
          <span class="cat-icon">{{ row.icon }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="分类名称" min-width="160" />
      <el-table-column prop="sort" label="排序" width="90" align="center" />
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '新增分类'" width="440px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" placeholder="如：手机数码" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="emoji，如 📱" style="width: 120px" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="1" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0"
            active-text="启用" inactive-text="禁用" />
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
  align-items: center;
  margin-bottom: 16px;
}

.tip {
  color: #86909c;
  font-size: 14px;
}

.cat-icon {
  font-size: 20px;
}
</style>
