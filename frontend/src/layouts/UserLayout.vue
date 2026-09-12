<script setup lang="ts">
/**
 * 用户端布局：顶部导航 + 内容区
 */
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { getMyNotifications } from '@/api/alert'
import { ref, onMounted } from 'vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const cartStore = useCartStore()

const unreadCount = ref(0)

const nickname = computed(() => userStore.user?.nickname || userStore.user?.username || '')

onMounted(async () => {
  if (userStore.isLoggedIn) {
    cartStore.refresh()
    try {
      const page = await getMyNotifications({ page: 1, size: 1 })
      unreadCount.value = page.unreadCount
    } catch { /* 忽略 */ }
  }
})

function handleUserCommand(command: string) {
  if (command === 'profile') router.push('/profile')
  if (command === 'orders') router.push('/orders')
  if (command === 'logout') {
    userStore.logout()
    cartStore.clear()
    router.push('/')
  }
}
</script>

<template>
  <div class="user-layout">
    <header class="header">
      <div class="header-inner">
        <router-link to="/" class="logo">
          <span class="logo-icon">比</span>
          <span class="logo-text">简购比价</span>
        </router-link>

        <nav class="nav">
          <router-link to="/" class="nav-link" :class="{ active: route.name === 'home' }">首页</router-link>
          <router-link to="/orders" class="nav-link" :class="{ active: route.name === 'orders' }">我的订单</router-link>
        </nav>

        <div class="header-right">
          <router-link to="/notifications" class="icon-btn" title="消息通知">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
              <el-icon :size="20"><Bell /></el-icon>
            </el-badge>
          </router-link>

          <router-link to="/cart" class="icon-btn" title="购物车">
            <el-badge :value="cartStore.count" :hidden="cartStore.count === 0" :max="99">
              <el-icon :size="20"><ShoppingCart /></el-icon>
            </el-badge>
          </router-link>

          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleUserCommand">
              <span class="user-entry">
                <el-avatar :size="30" class="user-avatar">{{ nickname.slice(0, 1) }}</el-avatar>
                <span class="user-name">{{ nickname }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button text @click="router.push('/login')">登录</el-button>
            <el-button type="primary" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">
      简购比价 · 多平台价格对比演示系统 · 平台均为模拟数据，不实际抓取
    </footer>
  </div>
</template>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 32px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 700;
  font-size: 18px;
  color: #1f2329;
}

.logo-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: #2563eb;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.nav {
  display: flex;
  gap: 8px;
  flex: 1;
}

.nav-link {
  padding: 6px 14px;
  border-radius: 8px;
  color: #4e5969;
  font-size: 15px;
  transition: all 0.2s;
}

.nav-link:hover {
  color: #2563eb;
  background: #f0f5ff;
}

.nav-link.active {
  color: #2563eb;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 18px;
}

.icon-btn {
  display: flex;
  align-items: center;
  color: #4e5969;
}

.icon-btn:hover {
  color: #2563eb;
}

.user-entry {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}

.user-avatar {
  background: #2563eb;
  font-size: 14px;
}

.user-name {
  font-size: 14px;
  color: #1f2329;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.main {
  flex: 1;
}

.footer {
  text-align: center;
  padding: 24px 16px;
  color: #86909c;
  font-size: 13px;
}

@media (max-width: 768px) {
  .nav {
    display: none;
  }
  .header-inner {
    gap: 12px;
  }
}
</style>
