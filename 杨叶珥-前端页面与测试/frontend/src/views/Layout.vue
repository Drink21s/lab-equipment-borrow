<template>
  <el-container class="layout">
    <el-aside width="210px" class="aside">
      <div class="logo">实验室设备借用</div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-title">{{ $route.meta.title || '' }}</div>
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            {{ userStore.realName }}
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ArrowDown, Search, Setting, Edit, Document, List, DataAnalysis, User, Bell } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const allMenus = [
  { path: '/equipment/list', title: '设备查询', icon: 'Search', roles: ['STUDENT', 'ADMIN', 'SUPER_ADMIN'] },
  { path: '/equipment/manage', title: '设备维护', icon: 'Setting', roles: ['ADMIN', 'SUPER_ADMIN'] },
  { path: '/borrow/apply', title: '借用申请', icon: 'Edit', roles: ['STUDENT'] },
  { path: '/borrow/my', title: '我的申请', icon: 'Document', roles: ['STUDENT'] },
  { path: '/borrow/audit', title: '借用审批', icon: 'List', roles: ['ADMIN', 'SUPER_ADMIN'] },
  { path: '/borrow/records', title: '借用记录', icon: 'Document', roles: ['STUDENT', 'ADMIN', 'SUPER_ADMIN'] },
  { path: '/stats/usage', title: '使用率统计', icon: 'DataAnalysis', roles: ['ADMIN', 'SUPER_ADMIN'] },
  { path: '/user/list', title: '用户管理', icon: 'User', roles: ['SUPER_ADMIN'] },
  { path: '/notice/list', title: '公告管理', icon: 'Bell', roles: ['STUDENT', 'ADMIN', 'SUPER_ADMIN'] }
]

const menus = computed(() => {
  const role = userStore.role
  return allMenus.filter(m => m.roles.includes(role))
})

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  height: 100%;
}
.aside {
  background: #304156;
}
.logo {
  height: 56px;
  line-height: 56px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  background: #2b3a4a;
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}
.header-title {
  font-size: 16px;
  color: #303133;
}
.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
  color: #303133;
}
.main {
  background: #f5f7fa;
}
</style>
