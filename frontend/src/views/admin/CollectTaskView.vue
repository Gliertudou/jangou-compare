<script setup lang="ts">
/**
 * 采集任务管理：CRUD + 启停 + 手动触发
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  adminGetTasks, adminCreateTask, adminUpdateTask, adminDeleteTask, adminRunTask,
  adminGetPlatforms,
} from '@/api/admin'
import { datetime } from '@/utils/format'
import type { CollectTask, Platform } from '@/types'

const tasks = ref<CollectTask[]>([])
const platforms = ref<Platform[]>([])
const total = ref(0)
const loading = ref(true)
const query = ref({ page: 1, size: 10 })

async function load() {
  loading.value = true
  try {
    const data = await adminGetTasks(query.value)
    tasks.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

/* ---- 新增/编辑 ---- */
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  name: '',
  platformId: null as number | null,
  cron: '0 0/30 * * * ?',
  enabled: 1,
  retryCount: 2,
  timeoutSeconds: 30,
})

const cronPresets = [
  { label: '每 30 分钟', value: '0 0/30 * * * ?' },
  { label: '每 1 小时', value: '0 0 0/1 * * ?' },
  { label: '每天 2 点', value: '0 0 2 * * ?' },
  { label: '每天 3 点', value: '0 0 3 * * ?' },
]

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', platformId: null, cron: '0 0/30 * * * ?', enabled: 1, retryCount: 2, timeoutSeconds: 30 })
  dialogVisible.value = true
}

function openEdit(t: CollectTask) {
  editingId.value = t.id
  Object.assign(form, {
    name: t.name,
    platformId: t.platformId,
    cron: t.cron,
    enabled: t.enabled,
    retryCount: t.retryCount,
    timeoutSeconds: t.timeoutSeconds,
  })
  dialogVisible.value = true
}

async function submit() {
  if (!form.name || !form.platformId || !form.cron) {
    ElMessage.warning('请完整填写任务信息')
    return
  }
  const data = { ...form, platformId: form.platformId }
  if (editingId.value) {
    await adminUpdateTask(editingId.value, data)
    ElMessage.success('更新成功（已重新调度）')
  } else {
    await adminCreateTask(data)
    ElMessage.success('创建成功')
  }
  dialogVisible.value = false
  load()
}

async function toggleEnabled(t: CollectTask) {
  await adminUpdateTask(t.id, {
    name: t.name,
    platformId: t.platformId,
    cron: t.cron,
    enabled: t.enabled === 1 ? 0 : 1,
    retryCount: t.retryCount,
    timeoutSeconds: t.timeoutSeconds,
  })
  load()
}

async function runTask(t: CollectTask) {
  await ElMessageBox.confirm(
    `手动触发「${t.name}」？执行为异步，稍后可在采集日志中查看结果`,
    '手动执行',
    { type: 'info' },
  )
  await adminRunTask(t.id)
  ElMessage.success('已触发执行')
}

async function handleDelete(t: CollectTask) {
  await ElMessageBox.confirm(`确定删除任务「${t.name}」？`, '警告', { type: 'warning' })
  await adminDeleteTask(t.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  platforms.value = await adminGetPlatforms()
  load()
})
</script>

<template>
  <div class="app-card">
    <div class="toolbar">
      <span class="tip">Quartz 调度，cron 格式：秒 分 时 日 月 周</span>
      <el-button type="primary" @click="openCreate">
        <el-icon><Plus /></el-icon>新增任务
      </el-button>
    </div>

    <el-table :data="tasks" v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="任务名称" min-width="140" />
      <el-table-column prop="platformName" label="采集平台" width="110" />
      <el-table-column prop="cron" label="Cron 表达式" width="150">
        <template #default="{ row }">
          <code class="cron">{{ row.cron }}</code>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="row.enabled === 1"
            @change="toggleEnabled(row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="retryCount" label="重试" width="70" align="center" />
      <el-table-column label="超时(s)" width="80" align="center">
        <template #default="{ row }">{{ row.timeoutSeconds }}</template>
      </el-table-column>
      <el-table-column label="上次执行" width="150">
        <template #default="{ row }">{{ datetime(row.lastRunTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button link type="success" @click="runTask(row)">
            <el-icon><CaretRight /></el-icon>执行
          </el-button>
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑采集任务' : '新增采集任务'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="任务名称" required>
          <el-input v-model="form.name" placeholder="如：京东价格采集" />
        </el-form-item>
        <el-form-item label="采集平台" required>
          <el-select v-model="form.platformId" placeholder="请选择平台" style="width: 100%">
            <el-option v-for="p in platforms" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="Cron 表达式" required>
          <el-input v-model="form.cron" placeholder="秒 分 时 日 月 周" />
          <div class="cron-presets">
            <el-tag
              v-for="p in cronPresets"
              :key="p.value"
              class="cron-tag"
              effect="plain"
              @click="form.cron = p.value"
            >{{ p.label }}</el-tag>
          </div>
        </el-form-item>
        <el-form-item label="重试次数">
          <el-input-number v-model="form.retryCount" :min="0" :max="5" />
        </el-form-item>
        <el-form-item label="超时（秒）">
          <el-input-number v-model="form.timeoutSeconds" :min="5" :max="300" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" :active-value="1" :inactive-value="0" />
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
  flex-wrap: wrap;
  gap: 10px;
}

.tip {
  color: #86909c;
  font-size: 13px;
}

.cron {
  background: #f7f8fa;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: #4e5969;
}

.cron-presets {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.cron-tag {
  cursor: pointer;
}

.cron-tag:hover {
  color: #2563eb;
  border-color: #2563eb;
}
</style>
