<script setup lang="ts">
/**
 * 管理端布局：侧边菜单 + 顶栏 + 内容区
 */
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const menus = [
  { path: '/admin/dashboard', title: '数据看板', icon: 'DataBoard' },
  { path: '/admin/users', title: '用户管理', icon: 'User' },
  { path: '/admin/products', title: '商品管理', icon: 'Goods' },
  { path: '/admin/categories', title: '分类管理', icon: 'Menu' },
  { path: '/admin/orders', title: '订单管理', icon: 'List' },
  { path: '/admin/payments', title: '支付记录', icon: 'Money' },
  { path: '/admin/platforms', title: '平台管理', icon: 'Link' },
  { path: '/admin/collect-tasks', title: '采集任务', icon: 'Timer' },
  { path: '/admin/collect-logs', title: '采集日志', icon: 'Document' },
]

function logout() {
  userStore.logout()
  router.push('/admin/login')
}
</script>

<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="aside">
      <div class="aside-logo">
        <span class="logo-icon">简</span>
        <span>简购比价后台</span>
      </div>
      <el-menu :default-active="activeMenu" router class="aside-menu">
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header">
        <div class="header-breadcrumb">{{ route.meta.title }}</div>
        <div class="header-right">
          <span class="welcome">{{ userStore.user?.nickname || userStore.user?.username }}</span>
          <el-button text @click="router.push('/')">
            <el-icon><HomeFilled /></el-icon>前台
          </el-button>
          <el-button text @click="logout">
            <el-icon><SwitchButton /></el-icon>退出
          </el-button>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-layout {
  height: 100vh;
}

.aside {
  background: #fff;
  border-right: 1px solid #f0f1f3;
  display: flex;
  flex-direction: column;
}

.aside-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-weight: 700;
  font-size: 16px;
  color: #1f2329;
  border-bottom: 1px solid #f0f1f3;
}

.logo-icon {
  width: 30px;
  height: 30px;
  border-radius: 8px;
  background: #2563eb;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
}

.aside-menu {
  border-right: none;
  padding: 8px;
}

.aside-menu .el-menu-item {
  border-radius: 8px;
  margin-bottom: 2px;
  height: 46px;
}

.aside-menu .el-menu-item.is-active {
  background: #f0f5ff;
  color: #2563eb;
  font-weight: 600;
}

.admin-header {
  background: #fff;
  border-bottom: 1px solid #f0f1f3;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
}

.header-breadcrumb {
  font-size: 16px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.welcome {
  color: #4e5969;
  font-size: 14px;
  margin-right: 8px;
}

.admin-main {
  background: #f7f8fa;
  padding: 20px;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .aside {
    width: 64px !important;
  }
  .aside-logo span:last-child {
    display: none;
  }
  .aside-menu .el-menu-item span {
    display: none;
  }
  .admin-main {
    padding: 12px;
  }
}
</style>
