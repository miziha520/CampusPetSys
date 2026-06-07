<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-title">用户管理</h1>
        <p class="page-subtitle">管理用户状态、密码和实名审核。</p>
      </div>
      <div class="toolbar">
        <el-input v-model="filters.keyword" clearable placeholder="用户名/昵称/手机号" style="width: 190px" />
        <el-select v-model="filters.role" clearable placeholder="角色" style="width: 120px">
          <el-option label="普通用户" value="user" />
          <el-option label="管理员" value="admin" />
        </el-select>
        <el-select v-model="filters.realNameStatus" clearable placeholder="实名状态" style="width: 130px">
          <el-option label="待审核" value="pending" />
          <el-option label="已通过" value="approved" />
          <el-option label="已拒绝" value="rejected" />
        </el-select>
        <el-button type="primary" @click="load">筛选</el-button>
      </div>
    </div>

    <div class="stat-strip">
      <div class="stat-card">
        <span>用户总数</span>
        <strong>{{ total }}</strong>
      </div>
      <div class="stat-card">
        <span>本页用户</span>
        <strong>{{ rows.length }}</strong>
      </div>
      <div class="stat-card">
        <span>待实名审核</span>
        <strong>{{ pendingRealNameCount }}</strong>
      </div>
    </div>

    <div class="panel">
      <el-table :data="rows" stripe>
        <el-table-column label="用户" min-width="190">
          <template #default="{ row }">
            <div class="user-cell">
              <img v-if="row.avatar" :src="row.avatar" />
              <span v-else>{{ avatarText(row) }}</span>
              <div>
                <strong>{{ row.nickname || row.username }}</strong>
                <p>{{ row.username }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" min-width="130" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.role === 'admin' ? '管理员' : '用户' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="账号状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="实名" min-width="170">
          <template #default="{ row }">
            <div>{{ row.realName || '-' }}</div>
            <el-tag v-if="row.realNameAuth" size="small" :type="realNameTagType(row.realNameStatus)">
              {{ realNameStatusText(row.realNameStatus) }}
            </el-tag>
            <el-tag v-else size="small" type="info">未提交</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="realNameReviewRemark" label="实名备注" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" min-width="290" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openPassword(row)">重置密码</el-button>
            <el-button
              size="small"
              :type="row.status === 1 ? 'danger' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button
              size="small"
              type="primary"
              :disabled="!row.realNameAuth || row.realNameStatus !== 'pending'"
              @click="openRealName(row)"
            >
              实名审核
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          background
          layout="prev, pager, next"
          :total="total"
          @current-change="load"
        />
      </div>
    </div>

    <el-dialog v-model="passwordDialog.visible" title="重置密码" width="420px">
      <el-form label-position="top">
        <el-form-item label="用户">
          <el-input :model-value="passwordDialog.row?.username" disabled />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordDialog.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitPassword">确认</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="realNameDialog.visible" title="实名审核" width="520px">
      <el-descriptions v-if="realNameDialog.row" :column="1" border>
        <el-descriptions-item label="用户">{{ realNameDialog.row.username }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ realNameDialog.row.realName }}</el-descriptions-item>
        <el-descriptions-item label="证件号码">{{ realNameDialog.row.idCardNo }}</el-descriptions-item>
      </el-descriptions>
      <el-input v-model="realNameDialog.remark" class="remark" type="textarea" :rows="3" placeholder="审核备注" />
      <template #footer>
        <el-button @click="realNameDialog.visible = false">取消</el-button>
        <el-button type="danger" :loading="saving" @click="submitRealName('rejected')">拒绝</el-button>
        <el-button type="primary" :loading="saving" @click="submitRealName('approved')">通过</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listUsers, resetUserPassword, reviewRealName, updateUserStatus } from '../api/adminUser'

const rows = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const saving = ref(false)
const filters = reactive({
  keyword: '',
  role: '',
  realNameStatus: ''
})
const passwordDialog = reactive({
  visible: false,
  row: null,
  newPassword: ''
})
const realNameDialog = reactive({
  visible: false,
  row: null,
  remark: ''
})

const pendingRealNameCount = computed(() => rows.value.filter((row) => row.realNameStatus === 'pending').length)

function avatarText(row) {
  return (row.nickname || row.username || 'U').slice(0, 1).toUpperCase()
}

function realNameStatusText(status) {
  if (status === 'approved') return '已通过'
  if (status === 'rejected') return '已拒绝'
  return '待审核'
}

function realNameTagType(status) {
  if (status === 'approved') return 'success'
  if (status === 'rejected') return 'danger'
  return 'warning'
}

async function load() {
  const data = await listUsers({
    page: page.value,
    size: size.value,
    keyword: filters.keyword || undefined,
    role: filters.role || undefined,
    realNameStatus: filters.realNameStatus || undefined
  })
  rows.value = data.records || []
  total.value = data.total || 0
}

async function toggleStatus(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(`确认${nextStatus === 1 ? '启用' : '禁用'}用户 ${row.username} 吗？`, '确认操作', {
    type: 'warning'
  })
  await updateUserStatus(row.id, nextStatus)
  ElMessage.success('用户状态已更新')
  await load()
}

function openPassword(row) {
  passwordDialog.visible = true
  passwordDialog.row = row
  passwordDialog.newPassword = ''
}

async function submitPassword() {
  if (!passwordDialog.newPassword) {
    ElMessage.warning('请填写新密码')
    return
  }
  saving.value = true
  try {
    await resetUserPassword(passwordDialog.row.id, passwordDialog.newPassword)
    ElMessage.success('密码已重置')
    passwordDialog.visible = false
  } finally {
    saving.value = false
  }
}

function openRealName(row) {
  realNameDialog.visible = true
  realNameDialog.row = row
  realNameDialog.remark = ''
}

async function submitRealName(status) {
  saving.value = true
  try {
    await reviewRealName(realNameDialog.row.id, {
      status,
      remark: realNameDialog.remark
    })
    ElMessage.success('实名审核已处理')
    realNameDialog.visible = false
    await load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-cell img,
.user-cell > span {
  width: 38px;
  height: 38px;
  border-radius: 50%;
}

.user-cell img {
  object-fit: cover;
}

.user-cell > span {
  display: grid;
  place-items: center;
  color: #fff;
  background: linear-gradient(135deg, #20372e, var(--primary));
  font-weight: 900;
}

.user-cell strong {
  color: #20372e;
}

.user-cell p {
  margin: 3px 0 0;
  color: var(--muted);
  font-size: 12px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

.remark {
  margin-top: 16px;
}
</style>
