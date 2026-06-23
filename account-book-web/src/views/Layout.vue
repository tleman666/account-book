<template>
  <el-container class="layout-container">
    <el-header class="layout-header">
      <div class="layout-brand">在线记账本</div>
      <div class="layout-actions">
        <span class="layout-user">{{ displayName }}</span>
        <el-button type="danger" plain size="small" class="btn-hover" @click="handleLogout">
          退出
        </el-button>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px" class="layout-aside">
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409eff"
        >
          <el-menu-item index="/bills">
            <el-icon><Wallet /></el-icon>
            <span>账单管理</span>
          </el-menu-item>
          <el-menu-item index="/categories">
            <el-icon><Folder /></el-icon>
            <span>分类管理</span>
          </el-menu-item>
          <el-menu-item index="/stats">
            <el-icon><DataAnalysis /></el-icon>
            <span>财务分析</span>
          </el-menu-item>
          <template v-if="adminMenu">
            <el-menu-item index="/admin/overview">
              <el-icon><Odometer /></el-icon>
              <span>系统概览</span>
            </el-menu-item>
            <el-menu-item index="/admin/users">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Wallet, Folder, DataAnalysis, Odometer, User } from '@element-plus/icons-vue'
import { logout } from '@/api/auth'
import { getStoredUser, setStoredUser } from '@/api/request'
import { isAdmin } from '@/utils/auth'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => route.path)

const adminMenu = computed(() => isAdmin())

const displayName = computed(() => {
  const user = getStoredUser()
  return user?.nickname || user?.username || '用户'
})

async function handleLogout() {
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
  try {
    await logout()
  } catch {
    /* 会话可能已过期，仍清除本地状态 */
  }
  setStoredUser(null)
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #304156;
  padding: 0 20px;
}

.layout-actions {
  display: flex;
  align-items: center;
}

.layout-aside {
  background: #304156;
}

.layout-main {
  background: #f5f7fa;
  padding: 20px;
}
</style>
