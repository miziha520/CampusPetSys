<template>
  <div>
    <div class="page-header">
      <div>
        <span class="eyebrow">My Applications</span>
        <h1 class="page-title">我的申请</h1>
        <p class="page-subtitle">查看领养申请和审核结果。</p>
      </div>
      <el-button type="primary" @click="load">刷新</el-button>
    </div>

    <div class="stat-strip">
      <div class="stat-card">
        <span>我的申请</span>
        <strong>{{ rows.length }}</strong>
      </div>
      <div class="stat-card">
        <span>待审核</span>
        <strong>{{ pendingCount }}</strong>
      </div>
      <div class="stat-card">
        <span>已通过</span>
        <strong>{{ approvedCount }}</strong>
      </div>
    </div>

    <div class="application-cards">
      <div v-for="row in rows.slice(0, 3)" :key="row.id" class="application-card">
        <div>
          <span :class="['status-pill', pillClass(row.status)]">{{ statusText(row.status) }}</span>
          <h2>{{ row.animalName || `动物 #${row.animalId}` }}</h2>
          <p>申请人：{{ row.applicantName }} · {{ row.applicantPhone }}</p>
        </div>
        <strong>{{ row.reviewRemark || '等待管理员审核' }}</strong>
      </div>
    </div>

    <div class="panel">
      <el-table :data="rows" stripe>
        <el-table-column prop="id" label="编号" width="90" />
        <el-table-column prop="animalName" label="动物名称" min-width="120" />
        <el-table-column prop="animalId" label="动物ID" width="100" />
        <el-table-column prop="applicantName" label="姓名" />
        <el-table-column prop="applicantPhone" label="手机号" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" min-width="180" />
        <el-table-column prop="reviewRemark" label="审核备注" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { myApplications } from '../api/adoption'

const rows = ref([])

const pendingCount = computed(() => rows.value.filter((row) => row.status === 'pending').length)
const approvedCount = computed(() => rows.value.filter((row) => row.status === 'approved').length)

function statusType(status) {
  if (status === 'approved') return 'success'
  if (status === 'rejected') return 'danger'
  return 'warning'
}

function statusText(status) {
  if (status === 'approved') return '已通过'
  if (status === 'rejected') return '已拒绝'
  return '待审核'
}

function pillClass(status) {
  if (status === 'approved') return ''
  if (status === 'rejected') return 'danger'
  return 'warning'
}

async function load() {
  rows.value = await myApplications()
}

onMounted(load)
</script>

<style scoped>
.application-cards {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.application-card {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 170px;
  padding: 18px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 20px;
  box-shadow: var(--shadow-soft);
}

.application-card h2 {
  margin: 14px 0 8px;
  color: #20372e;
  font-size: 24px;
}

.application-card p {
  margin: 0;
  color: var(--muted);
}

.application-card strong {
  margin-top: 18px;
  color: #40554d;
  line-height: 1.6;
}

@media (max-width: 1000px) {
  .application-cards {
    grid-template-columns: 1fr;
  }
}
</style>
