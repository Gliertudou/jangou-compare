<script setup lang="ts">
/**
 * 消息通知：系统通知 + 降价提醒通知
 */
import { ref, onMounted } from 'vue'
import { getMyNotifications, markNotificationRead, markAllNotificationsRead } from '@/api/alert'
import { datetime } from '@/utils/format'
import type { Notification } from '@/types'

const notifications = ref<Notification[]>([])
const total = ref(0)
const unreadCount = ref(0)
const loading = ref(true)
const query = ref({ page: 1, size: 10 })

async function load() {
  loading.value = true
  try {
    const data = await getMyNotifications(query.value)
    notifications.value = data.list
    total.value = data.total
    unreadCount.value = data.unreadCount
  } finally {
    loading.value = false
  }
}

async function readOne(n: Notification) {
  if (n.isRead) return
  await markNotificationRead(n.id)
  load()
}

async function readAll() {
  await markAllNotificationsRead()
  load()
}

onMounted(load)
</script>

<template>
  <div class="page-container">
    <div class="app-card">
      <div class="header-row">
        <div class="card-title">
          <el-icon><Bell /></el-icon>消息通知
          <el-badge v-if="unreadCount" :value="unreadCount" class="unread-badge" />
        </div>
        <el-button :disabled="!unreadCount" @click="readAll">全部已读</el-button>
      </div>

      <div v-loading="loading" class="notice-list">
        <div
          v-for="n in notifications"
          :key="n.id"
          class="notice-item"
          :class="{ unread: !n.isRead }"
          @click="readOne(n)"
        >
          <div class="notice-icon" :class="n.type === 'PRICE_DROP' ? 'drop' : 'system'">
            <el-icon v-if="n.type === 'PRICE_DROP'"><TrendCharts /></el-icon>
            <el-icon v-else><ChatDotRound /></el-icon>
          </div>
          <div class="notice-body">
            <div class="notice-title-row">
              <span class="notice-title">{{ n.title }}</span>
              <el-tag v-if="n.type === 'PRICE_DROP'" type="danger" size="small" effect="light">降价</el-tag>
              <el-tag v-else type="info" size="small" effect="light">系统</el-tag>
              <span v-if="!n.isRead" class="dot"></span>
            </div>
            <p class="notice-content">{{ n.content }}</p>
            <span class="notice-time">{{ datetime(n.createdAt) }}</span>
          </div>
        </div>
        <el-empty v-if="!loading && notifications.length === 0" description="暂无消息" />
      </div>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          :page-size="query.size"
          :total="total"
          layout="prev, pager, next"
          background
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-title {
  margin-bottom: 0;
}

.unread-badge {
  margin-left: 8px;
}

.notice-list {
  display: flex;
  flex-direction: column;
}

.notice-item {
  display: flex;
  gap: 14px;
  padding: 16px 12px;
  border-bottom: 1px solid #f0f1f3;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.2s;
}

.notice-item:hover {
  background: #f7f8fa;
}

.notice-item.unread {
  background: #f0f5ff;
}

.notice-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #fff;
  font-size: 18px;
}

.notice-icon.system {
  background: #86909c;
}

.notice-icon.drop {
  background: #e1251b;
}

.notice-body {
  flex: 1;
  min-width: 0;
}

.notice-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.notice-title {
  font-weight: 600;
  font-size: 14px;
  color: #1f2329;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #e1251b;
}

.notice-content {
  color: #4e5969;
  font-size: 13px;
  line-height: 1.6;
  margin: 6px 0;
}

.notice-time {
  color: #c9cdd4;
  font-size: 12px;
}
</style>
