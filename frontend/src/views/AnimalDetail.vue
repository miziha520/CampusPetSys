<template>
  <div>
    <div class="page-header">
      <div>
        <span class="eyebrow">Animal Profile</span>
        <h1 class="page-title">{{ animal?.name || '动物详情' }}</h1>
        <p class="page-subtitle">档案、识别、领养、动态和轨迹。</p>
      </div>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <section class="profile-hero">
      <div class="hero-media">
        <img v-if="animal?.coverImgUrl" :src="animal.coverImgUrl" />
        <div v-else class="empty-cover">暂无图片</div>
        <div class="hero-overlay">
          <span :class="['status-pill', statusType(animal?.status)]">{{ animal?.status || '未知' }}</span>
          <h2>{{ animal?.name || '动物详情' }}</h2>
          <p>{{ animal?.species || '未记录种类' }} · {{ animal?.firstLocation || '未知位置' }}</p>
        </div>
      </div>
      <aside class="hero-info">
        <div class="section-title">
          <h2>档案摘要</h2>
          <span class="status-pill info">#{{ animal?.id || '-' }}</span>
        </div>
        <div class="info-list">
          <div class="info-row"><span>初次发现</span><strong>{{ animal?.firstFoundTime || '-' }}</strong></div>
          <div class="info-row"><span>健康状况</span><strong>{{ animal?.healthStatus || '-' }}</strong></div>
          <div class="info-row">
            <span>是否绝育</span>
            <strong>{{ animal?.sterilization === true ? '是' : animal?.sterilization === false ? '否' : '-' }}</strong>
          </div>
          <div class="info-row"><span>动态记录</span><strong>{{ moments.length }} 条</strong></div>
          <div class="info-row"><span>轨迹点</span><strong>{{ trajectory.length }} 条</strong></div>
        </div>
        <p class="desc">{{ animal?.description || '暂无描述' }}</p>
      </aside>
    </section>

    <el-tabs class="detail-tabs" type="border-card">
      <el-tab-pane label="档案与识别">
        <el-row :gutter="18">
          <el-col :xs="24" :lg="12">
            <div class="panel">
              <div class="section-title"><h2>基础信息</h2></div>
              <el-descriptions :column="1" border>
                <el-descriptions-item label="种类">{{ animal?.species }}</el-descriptions-item>
                <el-descriptions-item label="状态">{{ animal?.status }}</el-descriptions-item>
                <el-descriptions-item label="初次发现位置">{{ animal?.firstLocation || '-' }}</el-descriptions-item>
                <el-descriptions-item label="初次发现时间">{{ animal?.firstFoundTime || '-' }}</el-descriptions-item>
                <el-descriptions-item label="健康状况">{{ animal?.healthStatus || '-' }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </el-col>
          <el-col :xs="24" :lg="12">
            <div class="panel recognize-panel">
              <div class="section-title">
                <h2>识别更新</h2>
                <span class="status-pill info">云识别参考</span>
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
          </el-col>
        </el-row>
      </el-tab-pane>

      <el-tab-pane v-if="!user.isAdmin" label="领养申请">
        <div class="panel apply-panel">
          <div class="section-title"><h2>申请领养</h2></div>
          <el-alert
            v-if="animal && animal.status !== '在校'"
            :title="`该动物当前状态为 ${animal.status || '未知'}，不可申请领养`"
            type="warning"
            show-icon
            :closable="false"
          />
          <el-form v-else label-position="top" class="form-grid">
            <el-form-item label="姓名">
              <el-input v-model="applyForm.applicantName" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="applyForm.applicantPhone" />
            </el-form-item>
            <el-form-item label="地址" class="wide">
              <el-input v-model="applyForm.applicantAddress" />
            </el-form-item>
            <el-form-item label="申请理由" class="wide">
              <el-input v-model="applyForm.reason" type="textarea" :rows="3" />
            </el-form-item>
            <el-button type="primary" :loading="applying" @click="submitApply">提交申请</el-button>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="动态记录">
        <el-row :gutter="18">
          <el-col v-if="!user.isAdmin" :xs="24" :lg="10">
            <div class="panel">
              <div class="section-title"><h2>发布动态</h2></div>
              <el-form label-position="top">
                <el-form-item label="内容">
                  <el-input
                    v-model="momentForm.content"
                    type="textarea"
                    :rows="3"
                    placeholder="记录动物状态、投喂情况或出现情况"
                  />
                </el-form-item>
                <el-form-item label="位置">
                  <el-input v-model="momentForm.location" placeholder="如：图书馆门口" />
                </el-form-item>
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
                <img v-if="momentForm.imagePreview" :src="momentForm.imagePreview" class="preview" />
                <el-button type="primary" :loading="posting" @click="submitMoment">发布动态</el-button>
              </el-form>
            </div>
          </el-col>
          <el-col :xs="24" :lg="user.isAdmin ? 24 : 14">
            <div class="panel moment-panel">
              <div class="section-title">
                <h2>动态时间线</h2>
                <span class="status-pill info">{{ moments.length }} 条</span>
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
      </el-tab-pane>

      <el-tab-pane label="活动轨迹">
        <div class="panel track-panel">
          <div class="section-title">
            <h2>活动轨迹</h2>
            <span class="status-pill info">{{ trajectory.length }} 条记录</span>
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
      </el-tab-pane>
    </el-tabs>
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
  if (status === '领养') return 'warning'
  if (status === '失踪') return 'danger'
  if (status === '毕业') return 'info'
  return ''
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
.profile-hero {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 360px;
  margin-bottom: 22px;
  overflow: hidden;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 26px;
  box-shadow: var(--shadow-card);
}

.hero-media {
  position: relative;
  min-height: 420px;
  background: #dfe9e4;
}

.hero-media img,
.empty-cover {
  width: 100%;
  height: 100%;
}

.hero-media img {
  display: block;
  object-fit: cover;
}

.empty-cover {
  display: grid;
  place-items: center;
  color: var(--muted);
}

.hero-media::after {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, rgba(18, 35, 29, 0.72), rgba(18, 35, 29, 0.08) 72%);
}

.hero-overlay {
  position: absolute;
  left: 34px;
  right: 34px;
  bottom: 30px;
  z-index: 1;
  color: #fff;
}

.hero-overlay .status-pill {
  color: #fff;
  background: rgba(255, 255, 255, 0.18);
  border-color: rgba(255, 255, 255, 0.28);
}

.hero-overlay h2 {
  margin: 18px 0 10px;
  font-size: clamp(42px, 6vw, 64px);
  line-height: 1;
  font-weight: 950;
  letter-spacing: 0;
}

.hero-overlay p {
  margin: 0;
  color: rgba(255, 255, 255, 0.82);
}

.hero-info {
  padding: 26px;
  background: rgba(255, 255, 255, 0.94);
  border-left: 1px solid var(--line);
}

.info-list {
  display: grid;
  gap: 2px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid var(--line-soft);
}

.info-row span {
  color: var(--muted);
}

.info-row strong {
  text-align: right;
}

.desc {
  margin: 18px 0 0;
  color: #44514b;
  line-height: 1.75;
}

.detail-tabs {
  border: 1px solid var(--line);
  border-radius: 20px;
  overflow: hidden;
  box-shadow: var(--shadow-soft);
}

.recognize-panel {
  display: grid;
  gap: 12px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 14px;
}

.form-grid .wide {
  grid-column: 1 / -1;
}

.preview {
  width: 170px;
  height: 116px;
  object-fit: cover;
  margin-bottom: 14px;
  border-radius: 14px;
}

.recognition-alert {
  margin-top: 4px;
}

.moment {
  padding: 16px;
  margin-bottom: 12px;
  background: var(--surface-soft);
  border: 1px solid var(--line-soft);
  border-radius: 16px;
}

.moment-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.moment-head strong {
  color: #20372e;
}

.moment p {
  color: #43554d;
  line-height: 1.7;
}

.moment-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-top: 10px;
}

.moment-images img {
  width: 108px;
  height: 82px;
  object-fit: cover;
  border-radius: 12px;
}

@media (max-width: 1100px) {
  .profile-hero {
    grid-template-columns: 1fr;
  }

  .hero-info {
    border-left: 0;
    border-top: 1px solid var(--line);
  }
}

@media (max-width: 700px) {
  .hero-media {
    min-height: 330px;
  }

  .hero-overlay {
    left: 22px;
    right: 22px;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
