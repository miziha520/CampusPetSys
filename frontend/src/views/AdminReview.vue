<template>
  <div>
    <div class="page-header">
      <div>
        <span class="eyebrow">Adoption Review</span>
        <h1 class="page-title">领养审核</h1>
        <p class="page-subtitle">查看申请信息并完成审核。</p>
      </div>
      <div class="toolbar">
        <el-select v-model="filters.status" clearable placeholder="状态" style="width: 150px" @change="load">
          <el-option label="待审核" value="pending" />
          <el-option label="已通过" value="approved" />
          <el-option label="已拒绝" value="rejected" />
        </el-select>
        <el-button type="primary" @click="load">刷新</el-button>
      </div>
    </div>

    <div class="stat-strip">
      <div class="stat-card">
        <span>当前列表</span>
        <strong>{{ total }}</strong>
      </div>
      <div class="stat-card">
        <span>待处理</span>
        <strong>{{ pendingCount }}</strong>
      </div>
      <div class="stat-card">
        <span>筛选状态</span>
        <strong>{{ filters.status ? statusText(filters.status) : '全部' }}</strong>
      </div>
    </div>

    <div class="panel">
        <el-table :data="rows" stripe>
          <el-table-column prop="id" label="申请ID" width="90" />
          <el-table-column prop="animalName" label="动物名称" min-width="120" />
          <el-table-column prop="animalId" label="动物ID" width="90" />
          <el-table-column prop="applicantName" label="申请人" min-width="110" />
          <el-table-column prop="applicantPhone" label="手机号" min-width="130" />
          <el-table-column prop="applicantAddress" label="地址" min-width="160" show-overflow-tooltip />
          <el-table-column prop="reason" label="申请理由" min-width="220" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="applyTime" label="申请时间" min-width="180" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button
                size="small"
                type="success"
                :disabled="row.status !== 'pending'"
                @click.stop="openReview(row, 'approved')"
              >
                通过
              </el-button>
              <el-button
                size="small"
                type="danger"
                :disabled="row.status !== 'pending'"
                @click.stop="openReview(row, 'rejected')"
              >
                拒绝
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

    <el-dialog v-model="dialog.visible" :title="dialog.status === 'approved' ? '通过申请' : '拒绝申请'" width="480px">
      <el-descriptions v-if="dialog.row" :column="1" border>
        <el-descriptions-item label="申请ID">{{ dialog.row.id }}</el-descriptions-item>
        <el-descriptions-item label="动物">{{ dialog.row.animalName }}（ID: {{ dialog.row.animalId }}）</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ dialog.row.applicantName }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ dialog.row.applicantPhone }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ dialog.row.applicantAddress }}</el-descriptions-item>
        <el-descriptions-item label="理由">{{ dialog.row.reason }}</el-descriptions-item>
      </el-descriptions>
      <el-input v-model="dialog.remark" class="remark" type="textarea" :rows="3" placeholder="审核备注" />
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="loading" @click="submitReview">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listApplications, reviewApplication } from '../api/adoption'

const rows = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)
const filters = reactive({
  status: 'pending'
})
const dialog = reactive({
  visible: false,
  row: null,
  status: 'approved',
  remark: ''
})

const pendingCount = computed(() => rows.value.filter((row) => row.status === 'pending').length)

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
  const data = await listApplications({
    page: page.value,
    size: size.value,
    status: filters.status || undefined
  })
  rows.value = data.records || []
  total.value = data.total || 0
}

function openReview(row, status) {
  dialog.visible = true
  dialog.row = row
  dialog.status = status
  dialog.remark = status === 'approved' ? '同意领养' : '暂不符合领养条件'
}

async function submitReview() {
  if (!dialog.row) return
  loading.value = true
  try {
    await reviewApplication({
      id: dialog.row.id,
      status: dialog.status,
      remark: dialog.remark
    })
    ElMessage.success('审核完成')
    dialog.visible = false
    await load()
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

.remark {
  margin-top: 16px;
}
</style>
