<template>
  <div class="auth-page">
    <section class="auth-visual">
      <span class="status-pill">校园动物观察站</span>
      <h1>记录每一次发现，守护校园里的流浪动物。</h1>
      <p>把随手拍识别、动物档案、动态轨迹、领养申请和猫舍维护整合到一个清晰的管理平台中。</p>
      <div class="visual-stats">
        <div><strong>档案</strong><span>持续记录</span></div>
        <div><strong>识别</strong><span>辅助建档</span></div>
        <div><strong>领养</strong><span>规范审核</span></div>
      </div>
    </section>

    <el-card class="auth-card" shadow="never">
      <span class="eyebrow">CampusPetSys</span>
      <h2>登录</h2>
      <p class="muted">进入校园流浪动物管理系统工作台</p>
      <el-form :model="form" label-position="top" @keyup.enter="submit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password autocomplete="current-password" />
        </el-form-item>
        <el-button type="primary" :loading="loading" class="full" @click="submit">登录系统</el-button>
      </el-form>
      <div class="switch">
        没有账号？
        <router-link to="/register">去注册</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/auth'
import { useUserStore } from '../stores/user'

const router = useRouter()
const user = useUserStore()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

function parseJwt(token) {
  try {
    const payload = token.split('.')[1]
    const normalized = payload.replace(/-/g, '+').replace(/_/g, '/')
    const json = decodeURIComponent(
      Array.from(atob(normalized), (char) => `%${char.charCodeAt(0).toString(16).padStart(2, '0')}`).join('')
    )
    return JSON.parse(json)
  } catch {
    return {}
  }
}

async function submit() {
  loading.value = true
  try {
    const token = await login(form)
    const payload = parseJwt(token)
    user.setSession({
      token,
      username: payload.username || form.username,
      role: payload.role || ''
    })
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(360px, 430px);
  align-items: stretch;
  justify-content: center;
  gap: 28px;
  min-height: 100vh;
  padding: 32px;
}

.auth-visual {
  position: relative;
  overflow: hidden;
  padding: 38px;
  color: #fff;
  background:
    linear-gradient(90deg, rgba(18, 35, 29, 0.9), rgba(18, 35, 29, 0.42)),
    url("https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=1500&q=85") center / cover;
  border-radius: 28px;
  box-shadow: var(--shadow-card);
}

.auth-visual .status-pill {
  color: #fff;
  background: rgba(255, 255, 255, 0.16);
  border-color: rgba(255, 255, 255, 0.28);
}

.auth-visual h1 {
  max-width: 620px;
  margin: 130px 0 18px;
  font-size: clamp(38px, 5vw, 64px);
  line-height: 1.02;
  font-weight: 950;
  letter-spacing: 0;
}

.auth-visual p {
  max-width: 520px;
  margin: 0;
  color: rgba(255, 255, 255, 0.82);
  line-height: 1.85;
}

.visual-stats {
  position: absolute;
  right: 24px;
  bottom: 24px;
  display: grid;
  grid-template-columns: repeat(3, 112px);
  gap: 10px;
}

.visual-stats div {
  padding: 14px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 16px;
  backdrop-filter: blur(14px);
}

.visual-stats strong,
.visual-stats span {
  display: block;
}

.visual-stats span {
  margin-top: 5px;
  color: rgba(255, 255, 255, 0.72);
  font-size: 12px;
}

.auth-card {
  display: grid;
  align-content: center;
  padding: 14px;
  border-radius: 28px;
  border-color: var(--line);
  box-shadow: var(--shadow-card);
}

h2 {
  margin: 8px 0 6px;
  color: #20372e;
  font-size: 34px;
  font-weight: 950;
  letter-spacing: 0;
}

.full {
  width: 100%;
}

.switch {
  margin-top: 18px;
  text-align: center;
  color: var(--muted);
}

.switch a {
  color: var(--primary);
  font-weight: 800;
}

@media (max-width: 900px) {
  .auth-page {
    grid-template-columns: 1fr;
    padding: 18px;
  }

  .auth-visual {
    min-height: 420px;
  }

  .auth-visual h1 {
    margin-top: 90px;
  }

  .visual-stats {
    position: static;
    grid-template-columns: repeat(3, 1fr);
    margin-top: 26px;
  }
}

@media (max-width: 640px) {
  .visual-stats {
    grid-template-columns: 1fr;
  }
}
</style>
