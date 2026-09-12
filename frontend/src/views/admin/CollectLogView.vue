<script setup lang="ts">
/**
 * 采集日志：分页查询（任务/平台/状态筛选）
 */
import { ref, onMounted } from 'vue'
import {
  adminGetLogs, adminGetTasks, adminGetPlatforms,
} from '@/api/admin'
import { datetime } from '@/utils/format'
import type { CollectLog, CollectTask, Platform } from '@/types'

const logs = ref<CollectLog[]>([])
const tasks = ref<CollectTask[]>([])
const platforms = ref<Platform[]>([])
const total = ref(0)
const loading = ref(true)

const query = ref({
  page: 1,
  size: 15,
  taskId: null as number | null,
  platformId: null as number | null,
  status: null as string | null,
})

async function load() {
  loading.value = true
  try {
    const data = await adminGetLogs(query.value)
    logs.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.value.page = 1
  load()
}

onMounted(async () => {
  const [t, p] = await Promise.all([adminGetTasks({ size: 100 }), adminGetPlatforms()])
  tasks.value = t.list
  platforms.value = p
  load()
})
</script>

<template>
  <div class="app-card">
    <div class="toolbar">
      <div class="filters">
        <el-select v-model="query.taskId" placeholder="全部任务" clearable style="width: 160px" @change="search">
          <el-option v-for="t in tasks" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
        <el-select v-model="query.platformId" placeholder="全部平台" clearable style="width: 130px" @change="search">
          <el-option v-for="p in platforms" :key="p.id" :label="p.name" :value="p.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px" @change="search">
          <el-option label="成功" value="SUCCESS" />
          <el-option label="失败" value="FAILED" />
        </el-select>
        <el-button type="primary" plain @click="search">
          <el-icon><Search /></el-icon>查询
        </el-button>
      </div>
    </div>

    <el-table :data="logs" v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="taskName" label="任务" min-width="140" />
      <el-table-column prop="platformName" label="平台" width="100" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'danger'" size="small">
            {{ row.status === 'SUCCESS' ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="采集条数" width="95" align="center">
        <template #default="{ row }">{{ row.itemsCount }}</template>
      </el-table-column>
      <el-table-column label="耗时" width="100" align="right">
        <template #default="{ row }">{{ row.costMs }} ms</template>
      </el-table-column>
      <el-table-column label="错误信息" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">{{ row.message || '-' }}</template>
      </el-table-column>
      <el-table-column label="执行时间" width="160">
        <template #default="{ row }">{{ datetime(row.createdAt) }}</template>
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
  </div>
</template>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 16px;
}

.filters {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
</style>
