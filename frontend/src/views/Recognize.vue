<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-title">随手拍识别</h1>
        <p class="page-subtitle">上传校园中拍到的动物图片，系统会匹配档案或自动建档</p>
      </div>
    </div>

    <el-row :gutter="18">
      <el-col :xs="24" :lg="10">
        <div class="panel">
          <div class="section-title">
            <h3>上传发现信息</h3>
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
                <div>拖拽图片到这里，或点击选择</div>
              </el-upload>
            </el-form-item>
            <el-form-item label="种类">
              <el-input v-model="form.species" placeholder="猫 / 狗" />
            </el-form-item>
            <el-form-item label="名称">
              <el-input v-model="form.name" placeholder="如：大橘" />
            </el-form-item>
            <el-form-item label="发现位置">
              <el-input v-model="form.location" placeholder="如：图书馆门口" />
            </el-form-item>
            <el-form-item label="描述">
              <el-input v-model="form.description" type="textarea" :rows="3" />
            </el-form-item>
            <el-button type="primary" :loading="loading" @click="submit">开始识别</el-button>
          </el-form>
        </div>
      </el-col>
      <el-col :xs="24" :lg="14">
        <div class="panel result-panel">
          <el-empty v-if="!result" description="识别结果会显示在这里" />
          <template v-else>
            <el-alert
              :title="result.matched ? '已匹配到已有动物档案' : '未匹配到已有动物，已自动创建档案'"
              :type="result.matched ? 'success' : 'warning'"
              show-icon
              :closable="false"
            />
            <div class="result-content">
              <img v-if="result.imageUrl" :src="result.imageUrl" class="result-img" />
              <div class="result-info">
                <div class="result-title">
                  <div>
                    <h2>{{ result.animal?.name }}</h2>
                    <p class="muted">编号：#{{ result.animal?.id }}</p>
                  </div>
                  <el-tag :type="result.matched ? 'success' : 'warning'">
                    {{ result.matched ? '已有档案' : '新建档案' }}
                  </el-tag>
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
      </el-col>
    </el-row>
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
.upload-icon {
  font-size: 30px;
  color: #2f7d5a;
}

.result-panel {
  min-height: 520px;
}

.result-content {
  display: grid;
  grid-template-columns: minmax(220px, 320px) 1fr;
  gap: 18px;
  margin-top: 18px;
}

.result-img {
  width: 100%;
  height: 260px;
  object-fit: cover;
  border-radius: 6px;
}

h2 {
  margin: 0 0 8px;
}

.result-info {
  min-width: 0;
}

.result-title {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.info-grid {
  display: grid;
  grid-template-columns: 72px 1fr;
  gap: 10px 12px;
  margin-bottom: 18px;
  padding: 14px;
  background: #f6faf8;
  border: 1px solid #e2ece7;
  border-radius: 8px;
}

.info-grid span {
  color: #788780;
}

.info-grid strong {
  color: #20372e;
  font-weight: 700;
}

@media (max-width: 820px) {
  .result-content {
    grid-template-columns: 1fr;
  }
}
</style>
