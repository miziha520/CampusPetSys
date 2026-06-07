<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-title">{{ animal?.name || '动物详情' }}</h1>
        <p class="page-subtitle">档案信息、领养申请、动态记录和活动轨迹</p>
      </div>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <el-row :gutter="18">
      <el-col :xs="24" :lg="9">
        <div class="panel">
          <img v-if="animal?.coverImgUrl" :src="animal.coverImgUrl" class="detail-img" />
          <div v-else class="empty-cover">暂无图片</div>
          <div class="profile-head">
            <div>
              <h2>{{ animal?.name }}</h2>
              <span class="muted">档案编号：#{{ animal?.id || '-' }}</span>
            </div>
            <el-tag :type="statusType(animal?.status)">{{ animal?.status || '未知' }}</el-tag>
          </div>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="种类">{{ animal?.species }}</el-descriptions-item>
            <el-descriptions-item label="状态">{{ animal?.status }}</el-descriptions-item>
            <el-descriptions-item label="初次发现位置">{{ animal?.firstLocation || '-' }}</el-descriptions-item>
            <el-descriptions-item label="初次发现时间">{{ animal?.firstFoundTime || '-' }}</el-descriptions-item>
            <el-descriptions-item label="健康状况">{{ animal?.healthStatus || '-' }}</el-descriptions-item>
            <el-descriptions-item label="绝育">
              {{ animal?.sterilization === true ? '是' : animal?.sterilization === false ? '否' : '-' }}
            </el-descriptions-item>
          </el-descriptions>
          <p class="desc">{{ animal?.description || '暂无描述' }}</p>
        </div>

        <div class="panel recognize-panel">
          <div class="section-title">
            <h3>识别更新</h3>
          </div>
          <el-button type="primary" :loading="recognizingCover" @click="recognizeCurrentCover">识别当前封面</el-button>

          <el-divider>或上传新图识别</el-divider>
          <el-upload
            action="#"
            :auto-upload="false"
            :limit="1"
            accept="image/*"
            :on-change="onArchiveImageChange"
            :on-remove="onArchiveImageRemove"
          >
            <el-button>选择识别图片</el-button>
          </el-upload>
          <img v-if="archiveImagePreview" :src="archiveImagePreview" class="preview" />
          <el-checkbox v-model="updateCover">同步更新封面</el-checkbox>
          <el-button type="primary" :loading="recognizingUpload" @click="submitArchiveRecognition">上传并识别</el-button>

          <el-alert
            v-if="recognitionResult"
            class="recognition-alert"
            :title="recognitionText"
            type="success"
            show-icon
            :closable="false"
          />
        </div>

        <div v-if="!user.isAdmin" class="panel apply-panel">
          <div class="section-title">
            <h3>申请领养</h3>
          </div>
          <el-alert
            v-if="animal && animal.status !== '在校'"
            :title="`该动物当前状态为 ${animal.status || '未知'}，不可申请领养`"
            type="warning"
            show-icon
            :closable="false"
          />
          <el-form v-else label-position="top">
            <el-form-item label="姓名">
              <el-input v-model="applyForm.applicantName" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="applyForm.applicantPhone" />
            </el-form-item>
            <el-form-item label="地址">
              <el-input v-model="applyForm.applicantAddress" />
            </el-form-item>
            <el-form-item label="申请理由">
              <el-input v-model="applyForm.reason" type="textarea" :rows="3" />
            </el-form-item>
            <el-button type="primary" :loading="applying" @click="submitApply">提交申请</el-button>
          </el-form>
        </div>
      </el-col>

      <el-col :xs="24" :lg="15">
        <div v-if="!user.isAdmin" class="panel">
          <div class="section-title">
            <h3>发布动态</h3>
          </div>
          <el-form label-position="top">
            <el-form-item label="内容">
              <el-input
                v-model="momentForm.content"
                type="textarea"
                :rows="3"
                placeholder="记录动物状态、投喂情况或出现情况"
              />
            </el-form-item>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="位置">
                  <el-input v-model="momentForm.location" placeholder="如：图书馆门口" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="图片">
                  <el-upload
                    action="#"
                    :auto-upload="false"
                    :limit="1"
                    accept="image/*"
                    :on-change="onMomentImageChange"
                    :on-remove="onMomentImageRemove"
                  >
                    <el-button>选择图片</el-button>
                  </el-upload>
                </el-form-item>
              </el-col>
            </el-row>
            <img v-if="momentForm.imagePreview" :src="momentForm.imagePreview" class="preview" />
            <el-button type="primary" :loading="posting" @click="submitMoment">发布动态</el-button>
          </el-form>
        </div>

        <div class="panel track-panel">
          <div class="section-title">
            <h3>活动轨迹</h3>
            <el-tag effect="plain">{{ trajectory.length }} 条记录</el-tag>
          </div>
          <el-timeline v-if="trajectory.length">
            <el-timeline-item
              v-for="point in trajectory"
              :key="point.momentId"
              :timestamp="point.createTime"
              placement="top"
            >
              <strong>{{ point.location }}</strong>
              <p>{{ point.content }}</p>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无轨迹记录" />
        </div>

        <div class="panel moment-panel">
          <div class="section-title">
            <h3>动态记录</h3>
            <el-tag effect="plain">{{ moments.length }} 条</el-tag>
          </div>
          <div v-for="moment in moments" :key="moment.id" class="moment">
            <div class="moment-head">
              <strong>{{ moment.location || '未知位置' }}</strong>
              <span class="muted">{{ moment.createTime }}</span>
            </div>
            <p>{{ moment.content }}</p>
            <div v-if="parseImages(moment.images).length" class="moment-images">
              <img v-for="src in parseImages(moment.images)" :key="src" :src="src" />
            </div>
          </div>
          <el-empty v-if="moments.length === 0" description="暂无动态" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAnimal, recognizeAnimalCover, recognizeExistingAnimal } from '../api/animal'
import { applyAdoption } from '../api/adoption'
import { addMoment, getTrajectory, listMoments } from '../api/moment'
import { uploadImage } from '../api/upload'
import { useUserStore } from '../stores/user'

const route = useRoute()
const user = useUserStore()
const animal = ref(null)
const trajectory = ref([])
const moments = ref([])
const applying = ref(false)
const posting = ref(false)
const recognizingCover = ref(false)
const recognizingUpload = ref(false)
const updateCover = ref(true)
const archiveImageFile = ref(null)
const archiveImagePreview = ref('')
const recognitionResult = ref(null)
const applyForm = reactive({
  applicantName: '',
  applicantPhone: '',
  applicantAddress: '',
  reason: ''
})
const momentForm = reactive({
  content: '',
  location: '',
  imageFile: null,
  imagePreview: ''
})

const recognitionText = computed(() => {
  if (!recognitionResult.value?.cloudEnabled) return '已更新档案识别信息'
  const name = recognitionResult.value.cloudAnimalName || '未返回动物标签'
  if (recognitionResult.value.cloudScore == null) return `云识别：${name}`
  return `云识别：${name}，置信度 ${(recognitionResult.value.cloudScore * 100).toFixed(2)}%`
})

function statusType(status) {
  if (status === '在校') return 'success'
  if (status === '领养') return 'warning'
  if (status === '失踪') return 'danger'
  return 'info'
}

async function load() {
  const id = route.params.id
  animal.value = await getAnimal(id)
  trajectory.value = await getTrajectory(id)
  const page = await listMoments(id, { page: 1, size: 20 })
  moments.value = page.records || []
}

function onArchiveImageChange(uploadFile) {
  archiveImageFile.value = uploadFile.raw
  archiveImagePreview.value = URL.createObjectURL(uploadFile.raw)
}

function onArchiveImageRemove() {
  archiveImageFile.value = null
  archiveImagePreview.value = ''
}

async function recognizeCurrentCover() {
  recognizingCover.value = true
  try {
    recognitionResult.value = await recognizeAnimalCover(route.params.id)
    ElMessage.success('已使用当前封面完成识别')
    await load()
  } finally {
    recognizingCover.value = false
  }
}

async function submitArchiveRecognition() {
  if (!archiveImageFile.value) {
    ElMessage.warning('请先选择识别图片')
    return
  }
  recognizingUpload.value = true
  try {
    const formData = new FormData()
    formData.append('file', archiveImageFile.value)
    formData.append('updateCover', String(updateCover.value))
    recognitionResult.value = await recognizeExistingAnimal(route.params.id, formData)
    ElMessage.success('识别信息已更新')
    archiveImageFile.value = null
    archiveImagePreview.value = ''
    await load()
  } finally {
    recognizingUpload.value = false
  }
}

function onMomentImageChange(uploadFile) {
  momentForm.imageFile = uploadFile.raw
  momentForm.imagePreview = URL.createObjectURL(uploadFile.raw)
}

function onMomentImageRemove() {
  momentForm.imageFile = null
  momentForm.imagePreview = ''
}

async function submitApply() {
  if (animal.value?.status !== '在校') {
    ElMessage.warning('该动物当前不可申请领养')
    return
  }
  applying.value = true
  try {
    await applyAdoption({
      animalId: Number(route.params.id),
      ...applyForm
    })
    ElMessage.success('申请已提交')
  } finally {
    applying.value = false
  }
}

async function submitMoment() {
  if (!momentForm.content.trim()) {
    ElMessage.warning('请填写动态内容')
    return
  }
  posting.value = true
  try {
    let imageUrl = ''
    if (momentForm.imageFile) {
      imageUrl = await uploadImage(momentForm.imageFile, 'moment')
    }
    await addMoment({
      animalId: Number(route.params.id),
      content: momentForm.content,
      location: momentForm.location,
      images: imageUrl ? JSON.stringify([imageUrl]) : ''
    })
    ElMessage.success('动态已发布')
    momentForm.content = ''
    momentForm.location = ''
    momentForm.imageFile = null
    momentForm.imagePreview = ''
    await load()
  } finally {
    posting.value = false
  }
}

function parseImages(images) {
  if (!images) return []
  try {
    const parsed = JSON.parse(images)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

onMounted(load)
</script>

<style scoped>
.detail-img,
.empty-cover {
  width: 100%;
  height: 260px;
  border-radius: 6px;
}

.detail-img {
  object-fit: cover;
}

.empty-cover {
  display: grid;
  place-items: center;
  color: #77857e;
  background: #e9efec;
}

h2,
h3 {
  margin: 16px 0 12px;
}

.profile-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin: 16px 0 14px;
}

.profile-head h2 {
  margin: 0 0 4px;
  color: #20372e;
  font-size: 24px;
}

.desc {
  color: #44514b;
  line-height: 1.7;
}

.apply-panel,
.recognize-panel,
.track-panel,
.moment-panel {
  margin-top: 18px;
}

.recognize-panel {
  display: grid;
  gap: 12px;
}

.preview {
  width: 160px;
  height: 110px;
  object-fit: cover;
  border-radius: 6px;
  margin-bottom: 14px;
}

.recognition-alert {
  margin-top: 4px;
}

.moment {
  padding: 14px 0;
  border-bottom: 1px solid #e5ede8;
}

.moment:last-child {
  border-bottom: 0;
}

.moment-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.moment-head strong {
  color: #20372e;
}

.moment-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 10px;
}

.moment-images img {
  width: 96px;
  height: 72px;
  object-fit: cover;
  border-radius: 6px;
}
</style>
