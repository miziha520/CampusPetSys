<template>
  <el-container class="shell">
    <el-aside width="260px" class="side">
      <div class="brand">
        <div class="brand-mark">宠</div>
        <div>
          <strong>CampusPetSys</strong>
          <span>校园流浪动物管理平台</span>
        </div>
      </div>

      <el-menu router :default-active="$route.path" class="menu">
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>总览</span>
        </el-menu-item>
        <el-menu-item index="/animals">
          <el-icon><Collection /></el-icon>
          <span>动物档案</span>
        </el-menu-item>
        <el-menu-item index="/houses">
          <el-icon><House /></el-icon>
          <span>猫舍维护</span>
        </el-menu-item>
        <el-menu-item index="/recognitions">
          <el-icon><View /></el-icon>
          <span>识别记录</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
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
        <el-menu-item v-if="user.isAdmin" index="/admin/users">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div class="search-box">
          <el-icon><Search /></el-icon>
          <span>搜索动物、位置、申请记录</span>
        </div>
        <div class="user-box">
          <span class="status-pill">{{ user.isAdmin ? '管理员' : '普通用户' }}</span>
          <span class="username">{{ user.nickname || user.username }}</span>
          <div class="avatar" @click="$router.push('/profile')">
            <img v-if="user.avatar" :src="user.avatar" />
            <span v-else>{{ avatarText }}</span>
          </div>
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
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  Camera,
  Collection,
  DataBoard,
  DocumentChecked,
  House,
  Operation,
  Search,
  User,
  UserFilled,
  View
} from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'

const user = useUserStore()
const router = useRouter()

const avatarText = computed(() => (user.username || 'U').slice(0, 1).toUpperCase())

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
  position: sticky;
  top: 0;
  height: 100vh;
  padding: 18px;
  background: rgba(255, 255, 255, 0.78);
  border-right: 1px solid var(--line);
  box-shadow: 10px 0 28px rgba(31, 61, 47, 0.04);
  backdrop-filter: blur(18px);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 8px 20px;
  border-bottom: 1px solid var(--line-soft);
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  color: #fff;
  background: linear-gradient(135deg, var(--primary), #55a77a);
  border-radius: 12px;
  font-weight: 900;
  box-shadow: 0 12px 24px rgba(39, 104, 79, 0.24);
}

.brand strong {
  display: block;
  color: #1f352c;
  font-size: 17px;
  letter-spacing: 0;
}

.brand span {
  display: block;
  margin-top: 3px;
  color: var(--muted);
  font-size: 12px;
}

.menu {
  padding: 16px 0;
  background: transparent;
  border-right: 0;
}

.menu::-webkit-scrollbar {
  height: 0;
}

.menu :deep(.el-menu-item) {
  height: 46px;
  margin-bottom: 7px;
  color: #4a5b53;
  border-radius: 12px;
}

.menu :deep(.el-menu-item.is-active) {
  color: var(--primary);
  background: var(--primary-soft);
  font-weight: 850;
}

.menu :deep(.el-menu-item:hover) {
  background: #f0f6f3;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  height: 74px;
  padding: 0 26px;
  background: rgba(255, 255, 255, 0.78);
  border-bottom: 1px solid var(--line);
  backdrop-filter: blur(16px);
}

.search-box {
  display: flex;
  align-items: center;
  gap: 10px;
  width: min(460px, 100%);
  height: 42px;
  padding: 0 14px;
  color: var(--muted);
  background: #f6faf8;
  border: 1px solid var(--line-soft);
  border-radius: 13px;
}

.user-box {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: nowrap;
}

.username {
  max-width: 160px;
  overflow: hidden;
  color: #20372e;
  font-weight: 800;
  text-overflow: ellipsis;
}

.avatar {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(135deg, #22362f, var(--primary));
  border-radius: 50%;
  cursor: pointer;
  font-weight: 900;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.main {
  padding: 26px;
}

@media (max-width: 900px) {
  .shell {
    display: block;
  }

  .side {
    position: static;
    width: 100% !important;
    height: auto;
    padding: 14px 14px 10px;
  }

  .brand {
    padding: 6px 4px 12px;
  }

  .menu {
    display: flex;
    gap: 8px;
    overflow-x: auto;
    padding: 12px 0 4px;
    white-space: nowrap;
    -webkit-overflow-scrolling: touch;
  }

  .menu :deep(.el-menu-item) {
    flex: 0 0 auto;
    margin-bottom: 0;
  }

  .topbar {
    height: auto;
    align-items: flex-start;
    flex-direction: column;
    gap: 10px;
    padding: 14px 16px;
  }

  .search-box {
    width: 100%;
  }

  .user-box {
    width: 100%;
    flex-wrap: wrap;
    white-space: normal;
  }

  .username {
    max-width: calc(100vw - 170px);
  }

  .main {
    padding: 18px 14px;
  }
}

@media (max-width: 520px) {
  .brand span,
  .search-box {
    display: none;
  }

  .menu :deep(.el-menu-item) {
    height: 40px;
    padding: 0 12px;
  }

  .menu :deep(.el-menu-item .el-icon) {
    margin-right: 5px;
  }

  .main {
    padding: 14px 10px;
  }
}
</style>
