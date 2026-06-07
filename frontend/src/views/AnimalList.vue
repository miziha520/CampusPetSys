<template>
  <div>
    <div class="page-header">
      <div>
        <span class="eyebrow">Animal Archive</span>
        <h1 class="page-title">动物档案</h1>
        <p class="page-subtitle">查看和维护校园内已记录的流浪动物。</p>
      </div>
      <div class="toolbar">
        <el-select v-model="filters.species" clearable placeholder="种类" style="width: 130px">
          <el-option label="猫" value="猫" />
          <el-option label="狗" value="狗" />
        </el-select>
        <el-select v-model="filters.status" clearable placeholder="状态" style="width: 130px">
          <el-option label="在校" value="在校" />
          <el-option label="领养" value="领养" />
          <el-option label="失踪" value="失踪" />
          <el-option label="毕业" value="毕业" />
        </el-select>
        <el-button type="primary" @click="load">筛选</el-button>
        <el-button v-if="user.isAdmin" type="success" @click="openCreate">新增档案</el-button>
      </div>
    </div>

    <div class="stat-strip four">
      <div class="stat-card">
        <span>当前档案</span>
        <strong>{{ total }}</strong>
        <small>数据库已记录</small>
      </div>
      <div class="stat-card">
        <span>本页展示</span>
        <strong>{{ animals.length }}</strong>
        <small>当前分页结果</small>
      </div>
      <div class="stat-card">
        <span>当前筛选</span>
        <strong>{{ activeFilterText }}</strong>
        <small>支持种类和状态</small>
      </div>
      <div class="stat-card">
        <span>在校动物</span>
        <strong>{{ inSchoolCount }}</strong>
        <small>本页统计</small>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col v-for="animal in animals" :key="animal.id" :xs="24" :sm="12" :lg="8">
        <el-card class="animal-card" shadow="never">
          <div class="click-area" @click="$router.push(`/animals/${animal.id}`)">
            <div class="cover-wrap">
              <img v-if="animal.coverImgUrl" :src="animal.coverImgUrl" class="cover" />
              <div v-else class="empty-cover">暂无图片</div>
              <el-tag class="status-tag" size="small" :type="statusType(animal.status)">
                {{ animal.status || '未知' }}
              </el-tag>
            </div>
            <div class="card-title">
              <strong>{{ animal.name }}</strong>
              <span>#{{ animal.id }}</span>
            </div>
            <div class="meta">
              <el-tag size="small" effect="plain">{{ animal.species || '未记录' }}</el-tag>
              <span>{{ animal.firstLocation || '未知位置' }}</span>
            </div>
            <p>{{ animal.description || '暂无描述' }}</p>
          </div>
          <div v-if="user.isAdmin" class="card-actions">
            <el-button size="small" @click.stop="openEdit(animal)">编辑</el-button>
            <el-button size="small" type="danger" @click.stop="removeAnimal(animal)">删除</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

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

    <el-dialog v-model="dialog.visible" :title="dialog.isEdit ? '编辑动物档案' : '新增动物档案'" width="560px">
      <el-form :model="form" label-position="top">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="名称">
              <el-input v-model="form.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="种类">
              <el-input v-model="form.species" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="发现位置">
              <el-input v-model="form.firstLocation" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="在校" value="在校" />
                <el-option label="领养" value="领养" />
                <el-option label="失踪" value="失踪" />
                <el-option label="毕业" value="毕业" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="健康状况">
              <el-input v-model="form.healthStatus" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否绝育">
              <el-select v-model="form.sterilization" clearable style="width: 100%">
                <el-option label="是" :value="true" />
                <el-option label="否" :value="false" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="封面图片">
          <el-upload
            action="#"
            :auto-upload="false"
            :limit="1"
            accept="image/*"
            :on-change="onCoverChange"
            :on-remove="onCoverRemove"
          >
            <el-button>选择封面图片</el-button>
          </el-upload>
          <img v-if="coverPreview" :src="coverPreview" class="cover-preview" />
        </el-form-item>
        <el-form-item label="封面图片 URL">
          <el-input v-model="form.coverImgUrl" placeholder="/uploads/animal/xxx.jpg" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveAnimal">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addAnimal, deleteAnimal, listAnimals, updateAnimal } from '../api/animal'
import { uploadImage } from '../api/upload'
import { useUserStore } from '../stores/user'

const user = useUserStore()
const animals = ref([])
const page = ref(1)
const size = ref(9)
const total = ref(0)
const saving = ref(false)
const coverFile = ref(null)
const coverPreview = ref('')
const filters = reactive({
  species: '',
  status: ''
})
const dialog = reactive({
  visible: false,
  isEdit: false
})
const form = reactive({
  id: null,
  name: '',
  species: '猫',
  firstLocation: '',
  healthStatus: '',
  sterilization: null,
  status: '在校',
  coverImgUrl: '',
  description: ''
})

const activeFilterText = computed(() => {
  const parts = [filters.species, filters.status].filter(Boolean)
  return parts.length ? parts.join(' / ') : '全部'
})
const inSchoolCount = computed(() => animals.value.filter((animal) => animal.status === '在校').length)

function statusType(status) {
  if (status === '在校') return 'success'
  if (status === '领养') return 'warning'
  if (status === '失踪') return 'danger'
  return 'info'
}

function resetForm() {
  Object.assign(form, {
    id: null,
    name: '',
    species: '猫',
    firstLocation: '',
    healthStatus: '',
    sterilization: null,
    status: '在校',
    coverImgUrl: '',
    description: ''
  })
  coverFile.value = null
  coverPreview.value = ''
}

function openCreate() {
  resetForm()
  dialog.isEdit = false
  dialog.visible = true
}

function openEdit(animal) {
  Object.assign(form, {
    id: animal.id,
    name: animal.name,
    species: animal.species,
    firstLocation: animal.firstLocation,
    healthStatus: animal.healthStatus,
    sterilization: animal.sterilization,
    status: animal.status,
    coverImgUrl: animal.coverImgUrl,
    description: animal.description
  })
  coverFile.value = null
  coverPreview.value = animal.coverImgUrl || ''
  dialog.isEdit = true
  dialog.visible = true
}

function onCoverChange(uploadFile) {
  coverFile.value = uploadFile.raw
  coverPreview.value = URL.createObjectURL(uploadFile.raw)
}

function onCoverRemove() {
  coverFile.value = null
  coverPreview.value = form.coverImgUrl || ''
}

async function load() {
  const data = await listAnimals({
    page: page.value,
    size: size.value,
    species: filters.species || undefined,
    status: filters.status || undefined
  })
  animals.value = data.records || []
  total.value = data.total || 0
}

async function saveAnimal() {
  saving.value = true
  try {
    if (coverFile.value) {
      form.coverImgUrl = await uploadImage(coverFile.value, 'animal')
    }
    if (dialog.isEdit) {
      await updateAnimal({ ...form })
      ElMessage.success('更新成功')
    } else {
      await addAnimal({ ...form })
      ElMessage.success('新增成功')
    }
    dialog.visible = false
    await load()
  } finally {
    saving.value = false
  }
}

async function removeAnimal(animal) {
  await ElMessageBox.confirm(`确认删除 ${animal.name} 的档案吗？`, '删除确认', {
    type: 'warning'
  })
  await deleteAnimal(animal.id)
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>

<style scoped>
.animal-card {
  margin-bottom: 16px;
  overflow: hidden;
  border-radius: 20px;
  transition: border-color 0.2s, transform 0.2s, box-shadow 0.2s;
}

.animal-card:hover {
  border-color: #2f7d5a;
  transform: translateY(-4px);
  box-shadow: var(--shadow-card);
}

.click-area {
  cursor: pointer;
}

.cover-wrap {
  position: relative;
  overflow: hidden;
  border-radius: 16px;
}

.cover-wrap .cover {
  height: 230px;
  transition: transform 0.25s;
}

.animal-card:hover .cover {
  transform: scale(1.03);
}

.empty-cover {
  display: grid;
  place-items: center;
  height: 230px;
  color: #77857e;
  background: #e9efec;
  border-radius: 16px;
}

.status-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  box-shadow: 0 8px 16px rgba(32, 48, 42, 0.12);
}

.card-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16px;
}

.card-title strong {
  font-size: 18px;
  color: #20372e;
}

.card-title span {
  color: #9aa8a1;
  font-size: 12px;
  font-weight: 700;
}

.meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 8px;
  color: #6f7d76;
  font-size: 13px;
}

p {
  min-height: 40px;
  margin: 8px 0 0;
  color: #44514b;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding-top: 12px;
  margin-top: 12px;
  border-top: 1px solid #e5ede8;
}

.cover-preview {
  display: block;
  width: 180px;
  height: 120px;
  object-fit: cover;
  margin-top: 10px;
  border-radius: 6px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 10px;
}
</style>
