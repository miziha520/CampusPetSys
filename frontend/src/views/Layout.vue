<template>
  <el-container class="shell">
    <el-aside width="230px" class="side">
      <div class="brand">
        <div class="brand-mark">宠</div>
        <div>
          <strong>校园动物管理</strong>
          <span>Campus Pet System</span>
        </div>
      </div>
      <el-menu router :default-active="$route.path" class="menu">
        <el-menu-item index="/animals">
          <el-icon><Collection /></el-icon>
          <span>动物档案</span>
        </el-menu-item>
        <el-menu-item index="/houses">
          <el-icon><House /></el-icon>
          <span>猫舍维护</span>
        </el-menu-item>
        <el-menu-item v-if="!user.isAdmin" index="/recognize">
          <el-icon><Camera /></el-icon>
          <span>随手拍识别</span>
        </el-menu-item>
        <el-menu-item v-if="!user.isAdmin" index="/applications">
          <el-icon><DocumentChecked /></el-icon>
          <span>我的申请</span>
        </el-menu-item>
        <el-menu-item v-if="user.isAdmin" index="/admin/reviews">
          <el-icon><Operation /></el-icon>
          <span>领养审核</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="topbar">
        <span class="muted">校园流浪动物档案、识别与领养协同平台</span>
        <div class="user-box">
          <el-tag v-if="user.role" effect="plain">{{ user.role === 'admin' ? '管理员' : '用户' }}</el-tag>
          <span class="username">{{ user.username }}</span>
          <el-button size="small" plain @click="logout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { Camera, Collection, DocumentChecked, House, Operation } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const user = useUserStore()
const router = useRouter()

function logout() {
  user.logout()
  router.push('/login')
}
</script>

<style scoped>
.shell {
  min-height: 100vh;
}

.side {
  background: #fbfdfc;
  border-right: 1px solid var(--line);
  box-shadow: 10px 0 28px rgba(31, 61, 47, 0.04);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 72px;
  padding: 0 18px;
  border-bottom: 1px solid var(--line);
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  color: #fff;
  background: linear-gradient(135deg, var(--primary), #55a77a);
  border-radius: 8px;
  font-weight: 800;
  box-shadow: 0 8px 18px rgba(47, 125, 90, 0.24);
}

.brand strong {
  display: block;
  color: #1f352c;
  letter-spacing: 0;
}

.brand span {
  display: block;
  margin-top: 3px;
  color: var(--muted);
  font-size: 12px;
}

.menu {
  border-right: 0;
  padding: 12px;
  background: transparent;
}

.menu :deep(.el-menu-item) {
  height: 44px;
  margin-bottom: 6px;
  border-radius: 8px;
  color: #4a5b53;
}

.menu :deep(.el-menu-item.is-active) {
  color: var(--primary);
  background: #eaf4ef;
  font-weight: 800;
}

.menu :deep(.el-menu-item:hover) {
  background: #f0f6f3;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255, 255, 255, 0.92);
  border-bottom: 1px solid var(--line);
  backdrop-filter: blur(10px);
}

.user-box {
  display: flex;
  align-items: center;
  gap: 10px;
}

.username {
  color: #20372e;
  font-weight: 700;
}

.main {
  padding: 26px;
}

@media (max-width: 820px) {
  .shell {
    display: block;
  }

  .side {
    width: 100% !important;
  }

  .brand {
    height: 64px;
  }

  .menu {
    display: flex;
    overflow-x: auto;
    padding: 10px 12px;
  }

  .menu :deep(.el-menu-item) {
    flex: 0 0 auto;
    margin-right: 6px;
    margin-bottom: 0;
  }

  .topbar {
    height: auto;
    padding: 12px 16px;
  }

  .main {
    padding: 18px 14px;
  }
}
</style>
