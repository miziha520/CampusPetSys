<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-title">个人中心</h1>
        <p class="page-subtitle">修改账号资料、头像、实名信息和登录密码。</p>
      </div>
    </div>

    <el-row :gutter="18">
      <el-col :xs="24" :lg="9">
        <div class="panel profile-card">
          <div class="avatar-large">
            <img v-if="form.avatar" :src="form.avatar" />
            <span v-else>{{ avatarText }}</span>
          </div>
          <h2>{{ form.nickname || form.username }}</h2>
          <p>{{ roleText }}</p>
          <el-upload
            action="#"
            :auto-upload="false"
            :show-file-list="false"
            accept="image/*"
            :on-change="onAvatarChange"
          >
            <el-button>选择头像</el-button>
          </el-upload>
          <el-button
            v-if="avatarFile"
            type="primary"
            :loading="uploadingAvatar"
            @click="uploadAvatar"
          >
            上传头像
          </el-button>
        </div>
      </el-col>

      <el-col :xs="24" :lg="15">
        <div class="panel">
          <div class="section-title">
            <h2>基本资料</h2>
            <span :class="['status-pill', realNamePillClass]">{{ realNameStatusText }}</span>
          </div>

          <el-form label-position="top">
            <el-row :gutter="14">
              <el-col :xs="24" :sm="12">
                <el-form-item label="用户名">
                  <el-input v-model="form.username" maxlength="20" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="昵称">
                  <el-input v-model="form.nickname" maxlength="50" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item>
              <el-checkbox v-model="providePhone">填写联系电话</el-checkbox>
            </el-form-item>
            <el-form-item v-if="providePhone" label="联系电话">
              <el-input v-model="form.phone" maxlength="20" placeholder="如：13800138000" />
            </el-form-item>

            <el-form-item>
              <el-checkbox v-model="form.realNameAuth">进行实名身份认证</el-checkbox>
            </el-form-item>
            <el-row v-if="form.realNameAuth" :gutter="14">
              <el-col :xs="24" :sm="12">
                <el-form-item label="真实姓名">
                  <el-input v-model="form.realName" maxlength="50" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="证件号码">
                  <el-input v-model="form.idCardNo" maxlength="30" show-password />
                </el-form-item>
              </el-col>
            </el-row>
            <el-alert
              v-if="form.realNameAuth && form.realNameReviewRemark"
              class="review-alert"
              :title="form.realNameReviewRemark"
              type="info"
              show-icon
              :closable="false"
            />

            <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存资料</el-button>
          </el-form>
        </div>

        <div class="panel password-panel">
          <div class="section-title">
            <h2>修改密码</h2>
          </div>
          <el-form label-position="top">
            <el-row :gutter="14">
              <el-col :xs="24" :sm="12">
                <el-form-item label="原密码">
                  <el-input v-model="passwordForm.oldPassword" type="password" show-password />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :sm="12">
                <el-form-item label="新密码">
                  <el-input v-model="passwordForm.newPassword" type="password" show-password />
                </el-form-item>
              </el-col>
            </el-row>
            <el-button :loading="savingPassword" @click="savePassword">修改密码</el-button>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { changePassword, getProfile, updateProfile } from '../api/user'
import { uploadImage } from '../api/upload'
import { useUserStore } from '../stores/user'

const user = useUserStore()
const savingProfile = ref(false)
const savingPassword = ref(false)
const uploadingAvatar = ref(false)
const avatarFile = ref(null)
const providePhone = ref(false)

const form = reactive({
  id: null,
  username: '',
  nickname: '',
  avatar: '',
  phone: '',
  role: '',
  realNameAuth: false,
  realName: '',
  idCardNo: '',
  realNameStatus: '',
  realNameReviewRemark: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: ''
})

const avatarText = computed(() => (form.nickname || form.username || 'U').slice(0, 1).toUpperCase())
const roleText = computed(() => (form.role === 'admin' ? '管理员' : '普通用户'))
const realNameStatusText = computed(() => {
  if (!form.realNameAuth) return '未启用实名'
  if (form.realNameStatus === 'approved') return '实名已通过'
  if (form.realNameStatus === 'rejected') return '实名已拒绝'
  return '实名待审核'
})
const realNamePillClass = computed(() => {
  if (!form.realNameAuth) return 'info'
  if (form.realNameStatus === 'approved') return ''
  if (form.realNameStatus === 'rejected') return 'danger'
  return 'warning'
})

watch(providePhone, (checked) => {
  if (!checked) {
    form.phone = ''
  }
})

watch(
  () => form.realNameAuth,
  (checked) => {
    if (!checked) {
      form.realName = ''
      form.idCardNo = ''
    }
  }
)

function fillForm(profile) {
  Object.assign(form, {
    id: profile.id,
    username: profile.username || '',
    nickname: profile.nickname || '',
    avatar: profile.avatar || '',
    phone: profile.phone || '',
    role: profile.role || '',
    realNameAuth: Boolean(profile.realNameAuth),
    realName: profile.realName || '',
    idCardNo: profile.idCardNo || '',
    realNameStatus: profile.realNameStatus || '',
    realNameReviewRemark: profile.realNameReviewRemark || ''
  })
  providePhone.value = Boolean(profile.phone)
  user.updateProfile({
    username: form.username,
    nickname: form.nickname,
    avatar: form.avatar
  })
}

async function load() {
  const profile = await getProfile()
  fillForm(profile)
}

function onAvatarChange(uploadFile) {
  avatarFile.value = uploadFile.raw
  form.avatar = URL.createObjectURL(uploadFile.raw)
}

async function uploadAvatar() {
  if (!avatarFile.value) return
  uploadingAvatar.value = true
  try {
    form.avatar = await uploadImage(avatarFile.value, 'avatar')
    avatarFile.value = null
    ElMessage.success('头像上传成功，请保存资料')
  } finally {
    uploadingAvatar.value = false
  }
}

async function saveProfile() {
  if (!form.username.trim()) {
    ElMessage.warning('用户名不能为空')
    return
  }
  savingProfile.value = true
  try {
    const result = await updateProfile({
      username: form.username,
      nickname: form.nickname,
      avatar: form.avatar,
      phone: providePhone.value ? form.phone : '',
      realNameAuth: form.realNameAuth,
      realName: form.realNameAuth ? form.realName : '',
      idCardNo: form.realNameAuth ? form.idCardNo : ''
    })
    if (result.token) {
      user.setSession({
        token: result.token,
        username: result.profile.username,
        role: result.profile.role,
        nickname: result.profile.nickname,
        avatar: result.profile.avatar
      })
    } else {
      user.updateProfile({
        username: result.profile.username,
        nickname: result.profile.nickname,
        avatar: result.profile.avatar
      })
    }
    fillForm(result.profile)
    ElMessage.success('资料保存成功')
  } finally {
    savingProfile.value = false
  }
}

async function savePassword() {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.warning('请填写原密码和新密码')
    return
  }
  savingPassword.value = true
  try {
    await changePassword({ ...passwordForm })
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    ElMessage.success('密码修改成功')
  } finally {
    savingPassword.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.profile-card {
  display: grid;
  justify-items: center;
  gap: 12px;
  text-align: center;
}

.avatar-large {
  display: grid;
  place-items: center;
  width: 132px;
  height: 132px;
  overflow: hidden;
  color: #fff;
  background: linear-gradient(135deg, #20372e, var(--primary));
  border-radius: 50%;
  font-size: 42px;
  font-weight: 950;
  box-shadow: var(--shadow-soft);
}

.avatar-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.profile-card h2 {
  margin: 8px 0 0;
  color: #20372e;
}

.profile-card p {
  margin: 0;
  color: var(--muted);
}

.password-panel {
  margin-top: 18px;
}

.review-alert {
  margin-bottom: 16px;
}
</style>
