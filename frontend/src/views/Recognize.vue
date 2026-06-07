<template>
  <div>
    <div class="page-header">
      <div>
        <span class="eyebrow">Recognition Flow</span>
        <h1 class="page-title">随手拍识别</h1>
        <p class="page-subtitle">上传动物图片，识别并匹配档案。</p>
      </div>
    </div>

    <div class="recognize-layout">
      <div class="panel">
        <div class="section-title">
          <h2>上传发现信息</h2>
          <span class="status-pill">Step 1</span>
        </div>
        <el-form label-position="top">
          <el-form-item label="动物图片">
            <el-upload
              drag
              action="#"
              :auto-upload="false"
              :limit="1"
              accept="image/*"
              :on-change="onFileChange"
              :on-remove="onFileRemove"
            >
              <el-icon class="upload-icon"><UploadFilled /></el-icon>
              <div class="upload-text">拖拽图片到这里，或点击选择</div>
              <p>建议上传清晰正脸或完整身体照片</p>
            </el-upload>
          </el-form-item>
          <el-row :gutter="12">
            <el-col :xs="24" :sm="12">
              <el-form-item label="种类">
                <el-input v-model="form.species" placeholder="猫 / 狗" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="名称">
                <el-input v-model="form.name" placeholder="如：大橘" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="发现位置">
            <el-input v-model="form.location" placeholder="如：图书馆门口" />
          </el-form-item>
          <el-form-item label="描述">
            <el-input v-model="form.description" type="textarea" :rows="3" />
          </el-form-item>
          <el-button type="primary" :loading="loading" class="full" @click="submit">开始识别</el-button>
        </el-form>
      </div>

      <div class="panel result-panel">
        <div class="stepper">
          <div :class="['step', file ? 'done' : '']">图片上传</div>
          <div :class="['step', result?.cloudEnabled ? 'done' : '']">云识别</div>
          <div :class="['step', result ? 'done' : '']">档案匹配</div>
        </div>

        <el-empty v-if="!result" description="识别结果会显示在这里" />
        <template v-else>
          <el-alert
            :title="result.matched ? '已匹配到已有动物档案' : '未匹配到已有动物，已自动创建档案'"
            :type="result.matched ? 'success' : 'warning'"
            show-icon
            :closable="false"
          />
          <div class="result-card">
            <img v-if="result.imageUrl" :src="result.imageUrl" class="result-img" />
            <div class="result-info">
              <div class="result-title">
                <div>
                  <span :class="['status-pill', result.matched ? '' : 'warning']">
                    {{ result.matched ? '已有档案' : '新建档案' }}
                  </span>
                  <h2>{{ result.animal?.name }}</h2>
                  <p class="muted">编号：#{{ result.animal?.id }}</p>
                </div>
              </div>
              <div class="info-grid">
                <span>种类</span><strong>{{ result.animal?.species }}</strong>
                <span>状态</span><strong>{{ result.animal?.status }}</strong>
                <span v-if="result.cloudEnabled">云识别</span><strong v-if="result.cloudEnabled">{{ cloudText }}</strong>
                <span>位置</span><strong>{{ result.animal?.firstLocation || '-' }}</strong>
                <span>描述</span><strong>{{ result.animal?.description || '-' }}</strong>
              </div>
              <el-button v-if="result.animal?.id" type="primary" @click="$router.push(`/animals/${result.animal.id}`)">
                查看档案
              </el-button>
            </div>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'
import { recognizeAnimal } from '../api/animal'

const loading = ref(false)
const file = ref(null)
const result = ref(null)
const form = reactive({
  species: '猫',
  name: '',
  location: '',
  description: ''
})

const cloudText = computed(() => {
  if (!result.value?.cloudAnimalName) return '未返回动物标签'
  if (result.value.cloudScore == null) return result.value.cloudAnimalName
  return `${result.value.cloudAnimalName}（置信度 ${(result.value.cloudScore * 100).toFixed(2)}%）`
})

function onFileChange(uploadFile) {
  file.value = uploadFile.raw
}

function onFileRemove() {
  file.value = null
}

async function submit() {
  if (!file.value) {
    ElMessage.warning('请先选择图片')
    return
  }
  if (!form.species.trim()) {
    ElMessage.warning('请填写动物种类')
    return
  }

  const data = new FormData()
  data.append('file', file.value)
  data.append('species', form.species)
  if (form.name) data.append('name', form.name)
  if (form.location) data.append('location', form.location)
  if (form.description) data.append('description', form.description)

  loading.value = true
  try {
    result.value = await recognizeAnimal(data)
    ElMessage.success(result.value.matched ? '匹配成功' : '已创建新档案')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.recognize-layout {
  display: grid;
  grid-template-columns: 430px minmax(0, 1fr);
  gap: 20px;
}

.upload-icon {
  color: var(--primary);
  font-size: 34px;
}

.upload-text {
  margin-top: 8px;
  color: #20372e;
  font-weight: 850;
}

:deep(.el-upload-dragger) {
  min-height: 230px;
  padding: 46px 20px;
  background:
    linear-gradient(135deg, rgba(39, 104, 79, 0.08), rgba(63, 111, 150, 0.08)),
    #f7fbf9;
  border-color: #a8c8b9;
  border-radius: 18px;
}

:deep(.el-upload-dragger p) {
  margin: 8px 0 0;
  color: var(--muted);
  font-size: 13px;
}

.full {
  width: 100%;
}

.result-panel {
  min-height: 560px;
}

.stepper {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-bottom: 18px;
}

.step {
  padding: 13px;
  color: var(--muted);
  background: #edf3ef;
  border-radius: 14px;
  font-weight: 850;
  text-align: center;
}

.step.done {
  color: var(--primary);
  background: var(--primary-soft);
}

.result-card {
  display: grid;
  grid-template-columns: minmax(230px, 320px) minmax(0, 1fr);
  gap: 20px;
  align-items: start;
  margin-top: 18px;
  padding: 18px;
  background: var(--surface-soft);
  border: 1px solid var(--line-soft);
  border-radius: 20px;
}

.result-img {
  width: 100%;
  height: 280px;
  object-fit: cover;
  border-radius: 16px;
}

.result-title h2 {
  margin: 12px 0 8px;
  color: #20372e;
  font-size: 30px;
  line-height: 1.1;
}

.info-grid {
  display: grid;
  grid-template-columns: 72px 1fr;
  gap: 11px 12px;
  margin: 18px 0;
  padding: 16px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 16px;
}

.info-grid span {
  color: var(--muted);
}

.info-grid strong {
  color: #20372e;
}

@media (max-width: 1100px) {
  .recognize-layout,
  .result-card {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 680px) {
  .stepper {
    grid-template-columns: 1fr;
  }
}
</style>
