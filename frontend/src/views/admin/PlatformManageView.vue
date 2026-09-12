<script setup lang="ts">
/**
 * 平台管理：比价平台 CRUD（演示命名，仅模拟数据）
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminGetPlatforms, adminCreatePlatform, adminUpdatePlatform, adminDeletePlatform } from '@/api/admin'
import { SOURCE_TYPES } from '@/utils/format'
import type { Platform } from '@/types'

const platforms = ref<Platform[]>([])
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    platforms.value = await adminGetPlatforms()
  } finally {
    loading.value = false
  }
}

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  name: '',
  code: '',
  logo: '#2563eb',
  sourceType: 'MOCK',
  baseUrl: '',
  status: 1,
})

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', code: '', logo: '#2563eb', sourceType: 'MOCK', baseUrl: '', status: 1 })
  dialogVisible.value = true
}

function openEdit(p: Platform) {
  editingId.value = p.id
  Object.assign(form, {
    name: p.name,
    code: p.code,
    logo: p.logo || '#2563eb',
    sourceType: p.sourceType,
    baseUrl: p.baseUrl || '',
    status: p.status,
  })
  dialogVisible.value = true
}

async function submit() {
  if (!form.name || !form.code) {
    ElMessage.warning('请填写平台名称与编码')
    return
  }
  const data = {
    name: form.name,
    code: form.code,
    logo: form.logo,
    sourceType: form.sourceType,
    baseUrl: form.baseUrl || undefined,
    status: form.status,
  }
  if (editingId.value) {
    await adminUpdatePlatform(editingId.value, data)
    ElMessage.success('更新成功')
  } else {
    await adminCreatePlatform(data)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  load()
}

async function handleDelete(p: Platform) {
  await ElMessageBox.confirm(
    `确定删除平台「${p.name}」？关联的平台商品价格将一并删除`,
    '警告',
    { type: 'warning' },
  )
  await adminDeletePlatform(p.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<template>
  <div class="app-card">
    <div class="notice">
      <el-icon><InfoFilled /></el-icon>
      平台均为演示命名。来源类型说明：{{ SOURCE_TYPES.MOCK }}（默认）、{{ SOURCE_TYPES.OPEN_API }}（预留）、{{ SOURCE_TYPES.PUBLIC_PAGE }}（预留，默认关闭）。本系统不实现真实爬虫。
    </div>

    <div class="toolbar">
      <span class="tip">共 {{ platforms.length }} 个平台</span>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>新增平台
      </el-button>
    </div>

    <el-table :data="platforms" v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="平台" width="150">
        <template #default="{ row }">
          <span class="platform-pill" :style="{ background: row.logo || '#2563eb' }">{{ row.name }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="code" label="编码" width="90" />
      <el-table-column label="来源类型" width="110" align="center">
        <template #default="{ row }">
          <el-tag size="small" :type="row.sourceType === 'MOCK' ? 'info' : 'warning'" effect="plain">
            {{ SOURCE_TYPES[row.sourceType] || row.sourceType }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="baseUrl" label="Base URL" min-width="180">
        <template #default="{ row }">{{ row.baseUrl || '-' }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '启用' : '停用' }}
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑平台' : '新增平台'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="平台名称" required>
          <el-input v-model="form.name" placeholder="如：京东（演示命名）" />
        </el-form-item>
        <el-form-item label="编码" required>
          <el-input v-model="form.code" placeholder="如：JD" style="width: 140px" :disabled="!!editingId" />
        </el-form-item>
        <el-form-item label="品牌色">
          <el-color-picker v-model="form.logo" />
        </el-form-item>
        <el-form-item label="来源类型">
          <el-select v-model="form.sourceType" style="width: 100%">
            <el-option label="模拟数据（默认）" value="MOCK" />
            <el-option label="开放接口（预留）" value="OPEN_API" />
            <el-option label="公开页面（预留，默认关闭）" value="PUBLIC_PAGE" />
          </el-select>
        </el-form-item>
        <el-form-item label="Base URL">
          <el-input v-model="form.baseUrl" placeholder="开放接口/公开页面地址（可选）" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0"
            active-text="启用" inactive-text="停用" />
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
.notice {
  background: #f0f5ff;
  color: #2563eb;
  border-radius: 8px;
  padding: 10px 14px;
  font-size: 13px;
  line-height: 1.6;
  margin-bottom: 16px;
  display: flex;
  gap: 6px;
}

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

.platform-pill {
  color: #fff;
  font-size: 13px;
  padding: 3px 14px;
  border-radius: 20px;
}
</style>
