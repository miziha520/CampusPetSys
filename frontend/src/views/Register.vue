<template>
  <div class="auth-page">
    <div class="auth-hero">
      <div class="brand-badge">新用户登记</div>
      <h1>加入校园动物守护记录</h1>
      <p>注册后可以提交随手拍识别、发布动物动态，并查看自己的领养申请进度。</p>
    </div>
    <el-card class="auth-card" shadow="never">
      <h2>注册</h2>
      <p class="muted">创建普通用户账号</p>
      <el-form :model="form" label-position="top" @keyup.enter="submit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password autocomplete="new-password" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-button type="primary" :loading="loading" class="full" @click="submit">注册</el-button>
      </el-form>
      <div class="switch">
        已有账号？
        <router-link to="/login">去登录</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../api/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  nickname: '',
  phone: ''
})

async function submit() {
  loading.value = true
  try {
    await register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  display: grid;
  grid-template-columns: minmax(280px, 520px) minmax(360px, 420px);
  align-items: center;
  justify-content: center;
  gap: 44px;
  min-height: 100vh;
  padding: 48px 24px;
  background:
    radial-gradient(circle at 18% 18%, rgba(217, 133, 59, 0.18), transparent 30%),
    linear-gradient(135deg, #eaf3ee 0%, #f8fbf9 62%, #edf5f1 100%);
}

.auth-hero {
  color: #1f352c;
}

.brand-badge {
  display: inline-flex;
  align-items: center;
  height: 32px;
  padding: 0 12px;
  color: var(--primary);
  background: #e3f1ea;
  border: 1px solid #c9e3d6;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 800;
}

.auth-hero h1 {
  max-width: 480px;
  margin: 18px 0 14px;
  font-size: 42px;
  line-height: 1.15;
  font-weight: 900;
}

.auth-hero p {
  max-width: 460px;
  margin: 0;
  color: #586a61;
  font-size: 16px;
  line-height: 1.8;
}

.auth-card {
  width: min(420px, 100%);
  padding: 10px;
  border-radius: 8px;
  border-color: #dce8e1;
  box-shadow: 0 24px 60px rgba(31, 61, 47, 0.12);
}

h2 {
  margin: 0 0 6px;
  font-size: 26px;
}

.full {
  width: 100%;
}

.switch {
  margin-top: 16px;
  text-align: center;
  color: #6f7d76;
}

.switch a {
  color: #2f7d5a;
  font-weight: 700;
}

@media (max-width: 860px) {
  .auth-page {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .auth-hero h1 {
    font-size: 32px;
  }
}
</style>
