<script setup lang="ts">
/**
 * 个人中心：基本资料 + 修改密码 + 我的降价提醒
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { updateProfile, updatePassword } from '@/api/auth'
import { getMyAlerts, updatePriceAlert, removePriceAlert } from '@/api/alert'
import { useUserStore } from '@/stores/user'
import { getMe } from '@/api/auth'
import { money, datetime } from '@/utils/format'
import type { PriceAlert } from '@/types'

const userStore = useUserStore()

/* ---- 基本资料 ---- */
const profileRef = ref<FormInstance>()
const profileForm = reactive({
  nickname: userStore.user?.nickname || '',
  phone: userStore.user?.phone || '',
  email: userStore.user?.email || '',
})

const profileRules: FormRules = {
  phone: [{ pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
}

async function saveProfile() {
  await profileRef.value?.validate()
  await updateProfile(profileForm)
  const fresh = await getMe()
  userStore.setUser(fresh)
  ElMessage.success('资料已更新')
}

/* ---- 修改密码 ---- */
const pwdRef = ref<FormInstance>()
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const pwdRules: FormRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度 6-20 位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_r, v, cb) => (v !== pwdForm.newPassword ? cb(new Error('两次输入不一致')) : cb()),
      trigger: 'blur',
    },
  ],
}

async function savePassword() {
  await pwdRef.value?.validate()
  await updatePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
  ElMessage.success('密码修改成功')
  pwdRef.value?.resetFields()
}

/* ---- 降价提醒 ---- */
const alerts = ref<PriceAlert[]>([])
const alertsLoading = ref(false)

async function loadAlerts() {
  alertsLoading.value = true
  try {
    alerts.value = await getMyAlerts()
  } finally {
    alertsLoading.value = false
  }
}

async function toggleAlert(alert: PriceAlert) {
  await updatePriceAlert(alert.id, { enabled: alert.enabled ? 0 : 1 })
  loadAlerts()
}

async function deleteAlert(alert: PriceAlert) {
  await removePriceAlert(alert.id)
  ElMessage.success('已删除')
  loadAlerts()
}

onMounted(loadAlerts)
</script>

<template>
  <div class="page-container profile-page">
    <div class="app-card">
      <div class="card-title"><el-icon><User /></el-icon>基本资料</div>
      <el-form
        ref="profileRef"
        :model="profileForm"
        :rules="profileRules"
        label-width="80px"
        style="max-width: 480px"
      >
        <el-form-item label="用户名">
          <el-input :model-value="userStore.user?.username" disabled />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveProfile">保存资料</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="app-card">
      <div class="card-title"><el-icon><Lock /></el-icon>修改密码</div>
      <el-form
        ref="pwdRef"
        :model="pwdForm"
        :rules="pwdRules"
        label-width="80px"
        style="max-width: 480px"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="savePassword">修改密码</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="app-card">
      <div class="card-title"><el-icon><Bell /></el-icon>我的降价提醒</div>
      <el-table :data="alerts" v-loading="alertsLoading" style="width: 100%">
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="alert-product">
              <img :src="row.image || ''" class="thumb" />
              <div>
                <div class="p-name" @click="$router.push(`/compare/${row.productId}`)">
                  {{ row.productName }}
                </div>
                <div class="p-platform">{{ row.platformName || '任一平台' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="目标价" width="110" align="right">
          <template #default="{ row }">
            <span class="price-text">{{ money(row.targetPrice) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="当前到手" width="180">
          <template #default="{ row }">
            <span v-if="row.currentFinalPrice">
              {{ money(row.currentFinalPrice) }}
              <em class="p-platform">（{{ row.currentPlatformName }}）</em>
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
              {{ row.enabled ? '监控中' : '已停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="上次通知" width="150">
          <template #default="{ row }">{{ datetime(row.lastNotifiedAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="130" align="center">
          <template #default="{ row }">
            <el-button link :type="row.enabled ? 'warning' : 'success'" @click="toggleAlert(row)">
              {{ row.enabled ? '停用' : '启用' }}
            </el-button>
            <el-button link type="danger" @click="deleteAlert(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!alertsLoading && alerts.length === 0" description="暂无降价提醒，去比价页设置吧" />
    </div>
  </div>
</template>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.app-card {
  margin-bottom: 0;
}

.card-title {
  margin-bottom: 20px;
}

.alert-product {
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
}

.p-name {
  font-size: 14px;
  color: #1f2329;
  cursor: pointer;
}

.p-name:hover {
  color: #2563eb;
}

.p-platform {
  font-size: 12px;
  color: #86909c;
  font-style: normal;
  margin-top: 2px;
}
</style>
