<template>
  <div>
    <div class="page-header">
      <div>
        <span class="eyebrow">Cat House</span>
        <h1 class="page-title">猫舍维护</h1>
        <p class="page-subtitle">维护猫舍、投喂点和负责人信息。</p>
      </div>
      <div class="toolbar">
        <el-button type="primary" @click="load">刷新</el-button>
        <el-button v-if="user.isAdmin" type="success" @click="openCreate">新增猫舍</el-button>
      </div>
    </div>

    <div class="stat-strip four">
      <div class="stat-card">
        <span>猫舍/投喂点</span>
        <strong>{{ total }}</strong>
      </div>
      <div class="stat-card">
        <span>本页记录</span>
        <strong>{{ rows.length }}</strong>
      </div>
      <div class="stat-card">
        <span>维护重点</span>
        <strong>{{ maintenanceCount }}</strong>
        <small>设备状态为需维护</small>
      </div>
      <div class="stat-card">
        <span>正常点位</span>
        <strong>{{ normalCount }}</strong>
        <small>当前页统计</small>
      </div>
    </div>

    <div class="house-grid">
      <div v-for="house in rows.slice(0, 3)" :key="house.id" class="house-card">
        <div class="house-head">
          <div>
            <strong>{{ house.name }}</strong>
            <p>{{ house.locationDesc || '未记录位置' }}</p>
          </div>
          <el-tag :type="deviceType(house.deviceStatus)">{{ house.deviceStatus || '未记录' }}</el-tag>
        </div>
        <div class="house-meta">
          <span>负责人：{{ house.keeperName || '-' }}</span>
          <span>更新：{{ house.updateTime || '-' }}</span>
        </div>
      </div>
    </div>

    <div class="panel">
      <el-table :data="rows" stripe>
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="name" label="名称" min-width="140" />
        <el-table-column prop="locationDesc" label="位置" min-width="180" show-overflow-tooltip />
        <el-table-column prop="deviceStatus" label="设备状态" width="130">
          <template #default="{ row }">
            <el-tag :type="deviceType(row.deviceStatus)">
              {{ row.deviceStatus || '未记录' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="keeperName" label="负责人" width="120" />
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
        <el-table-column prop="updateTime" label="更新时间" min-width="180" />
        <el-table-column v-if="user.isAdmin" label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialog.visible" :title="dialog.isEdit ? '编辑猫舍' : '新增猫舍'" width="520px">
      <el-form :model="form" label-position="top">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="位置描述">
          <el-input v-model="form.locationDesc" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="设备状态">
              <el-select v-model="form.deviceStatus" style="width: 100%">
                <el-option label="正常" value="正常" />
                <el-option label="需维护" value="需维护" />
                <el-option label="停用" value="停用" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="负责人">
              <el-input v-model="form.keeperName" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addHouse, deleteHouse, listHouses, updateHouse } from '../api/house'
import { useUserStore } from '../stores/user'

const user = useUserStore()
const rows = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const saving = ref(false)
const dialog = reactive({
  visible: false,
  isEdit: false
})
const form = reactive({
  id: null,
  name: '',
  locationDesc: '',
  deviceStatus: '正常',
  keeperName: '',
  remark: ''
})

const maintenanceCount = computed(() => rows.value.filter((row) => row.deviceStatus === '需维护').length)
const normalCount = computed(() => rows.value.filter((row) => row.deviceStatus === '正常').length)

function deviceType(status) {
  if (status === '正常') return 'success'
  if (status === '需维护') return 'warning'
  if (status === '停用') return 'danger'
  return 'info'
}

function resetForm() {
  Object.assign(form, {
    id: null,
    name: '',
    locationDesc: '',
    deviceStatus: '正常',
    keeperName: '',
    remark: ''
  })
}

function openCreate() {
  resetForm()
  dialog.isEdit = false
  dialog.visible = true
}

function openEdit(row) {
  Object.assign(form, row)
  dialog.isEdit = true
  dialog.visible = true
}

async function load() {
  const data = await listHouses({
    page: page.value,
    size: size.value
  })
  rows.value = data.records || []
  total.value = data.total || 0
}

async function save() {
  saving.value = true
  try {
    if (dialog.isEdit) {
      await updateHouse({ ...form })
      ElMessage.success('更新成功')
    } else {
      await addHouse({ ...form })
      ElMessage.success('新增成功')
    }
    dialog.visible = false
    await load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除 ${row.name} 吗？`, '删除确认', {
    type: 'warning'
  })
  await deleteHouse(row.id)
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>

<style scoped>
.house-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.house-card {
  padding: 18px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 20px;
  box-shadow: var(--shadow-soft);
}

.house-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.house-head strong {
  color: #20372e;
  font-size: 18px;
}

.house-head p,
.house-meta {
  color: var(--muted);
  font-size: 13px;
}

.house-head p {
  margin: 8px 0 0;
}

.house-meta {
  display: grid;
  gap: 6px;
  margin-top: 18px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

@media (max-width: 1000px) {
  .house-grid {
    grid-template-columns: 1fr;
  }
}
</style>
