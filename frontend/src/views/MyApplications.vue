<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-title">我的申请</h1>
        <p class="page-subtitle">查看本人提交的领养申请</p>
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

async function load() {
  rows.value = await myApplications()
}

onMounted(load)
</script>
