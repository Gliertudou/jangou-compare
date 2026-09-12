<script setup lang="ts">
/**
 * 用户管理：搜索 + 新增/编辑/删除 + 重置密码 + 禁用启用
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import {
  adminGetUsers, adminCreateUser, adminUpdateUser,
  adminDeleteUser, adminResetPassword,
} from '@/api/admin'
import { datetime } from '@/utils/format'
import type { UserInfo } from '@/types'

const users = ref<UserInfo[]>([])
const total = ref(0)
const loading = ref(true)
const keyword = ref('')
const query = ref({ page: 1, size: 10 })

async function load() {
  loading.value = true
  try {
    const data = await adminGetUsers({ ...query.value, keyword: keyword.value || undefined })
    users.value = data.list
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
const formRef = ref<FormInstance>()
const form = reactive({
  username: '',
  password: '',
  nickname: '',
  role: 'USER',
  status: 1,
})

function openCreate() {
  editingId.value = null
  Object.assign(form, { username: '', password: '', nickname: '', role: 'USER', status: 1 })
  dialogVisible.value = true
}

function openEdit(user: UserInfo) {
  editingId.value = user.id
  Object.assign(form, {
    username: user.username,
    password: '',
    nickname: user.nickname || '',
    role: user.role,
    status: user.status,
  })
  dialogVisible.value = true
}

async function submit() {
  if (editingId.value) {
    await adminUpdateUser(editingId.value, {
      nickname: form.nickname,
      role: form.role,
      status: form.status,
    })
    ElMessage.success('更新成功')
  } else {
    if (!form.username || !form.password) {
      ElMessage.warning('请填写用户名和密码')
      return
    }
    await adminCreateUser({
      username: form.username,
      password: form.password,
      nickname: form.nickname || undefined,
      role: form.role,
      status: form.status,
    })
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  load()
}

async function handleDelete(user: UserInfo) {
  await ElMessageBox.confirm(`确定删除用户「${user.username}」？`, '警告', { type: 'warning' })
  await adminDeleteUser(user.id)
  ElMessage.success('已删除')
  load()
}

async function handleResetPwd(user: UserInfo) {
  const { value } = await ElMessageBox.prompt(
    `为用户「${user.username}」设置新密码（6-20 位）`,
    '重置密码',
    { inputPattern: /^.{6,20}$/, inputErrorMessage: '密码长度 6-20 位' },
  )
  await adminResetPassword(user.id, value)
  ElMessage.success('密码已重置')
}

onMounted(load)
</script>

<template>
  <div class="app-card">
    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索用户名/昵称"
        clearable
        style="width: 240px"
        @keyup.enter="search"
        @clear="search"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>新增用户
      </el-button>
    </div>

    <el-table :data="users" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" width="130" />
      <el-table-column prop="nickname" label="昵称" width="130" />
      <el-table-column prop="phone" label="手机号" width="130">
        <template #default="{ row }">{{ row.phone || '-' }}</template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="170">
        <template #default="{ row }">{{ row.email || '-' }}</template>
      </el-table-column>
      <el-table-column label="角色" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">
            {{ row.role === 'ADMIN' ? '管理员' : '用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" width="150">
        <template #default="{ row }">{{ datetime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="230" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="handleResetPwd(row)">重置密码</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑用户' : '新增用户'" width="440px">
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" :disabled="!!editingId" placeholder="登录用户名" />
        </el-form-item>
        <el-form-item v-if="!editingId" label="密码" required>
          <el-input v-model="form.password" type="password" show-password placeholder="6-20 位" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 100%">
            <el-option label="普通用户" value="USER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0"
            active-text="正常" inactive-text="禁用" />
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
}
</style>
