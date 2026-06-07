<template>
  <div>
    <div class="page-header">
      <div>
        <h1 class="page-title">识别记录</h1>
        <p class="page-subtitle">查看随手拍和档案识别的历史结果。</p>
      </div>
      <div class="toolbar">
        <el-input v-model="filters.animalId" clearable placeholder="动物ID" style="width: 120px" />
        <el-select v-model="filters.sourceType" clearable placeholder="来源" style="width: 150px">
          <el-option label="随手拍识别" value="quick" />
          <el-option label="上传新图" value="archive_upload" />
          <el-option label="识别封面" value="cover" />
        </el-select>
        <el-button type="primary" @click="load">筛选</el-button>
      </div>
    </div>

    <div class="stat-strip">
      <div class="stat-card">
        <span>记录总数</span>
        <strong>{{ total }}</strong>
      </div>
      <div class="stat-card">
        <span>本页记录</span>
        <strong>{{ rows.length }}</strong>
      </div>
      <div class="stat-card">
        <span>匹配成功</span>
        <strong>{{ matchedCount }}</strong>
      </div>
    </div>

    <div class="panel">
      <el-table :data="rows" stripe>
        <el-table-column label="图片" width="110">
          <template #default="{ row }">
            <img v-if="row.imageUrl" :src="row.imageUrl" class="record-img" />
            <div v-else class="empty-img">无图</div>
          </template>
        </el-table-column>
        <el-table-column prop="animalId" label="动物ID" width="90" />
        <el-table-column prop="sourceType" label="来源" width="120">
          <template #default="{ row }">{{ sourceText(row.sourceType) }}</template>
        </el-table-column>
        <el-table-column prop="matched" label="匹配" width="100">
          <template #default="{ row }">
            <el-tag :type="row.matched ? 'success' : 'warning'">{{ row.matched ? '已匹配' : '新建档案' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cloudProvider" label="服务商" width="100" />
        <el-table-column prop="cloudAnimalName" label="云识别标签" min-width="130" />
        <el-table-column prop="cloudScore" label="置信度" width="120">
          <template #default="{ row }">
            {{ row.cloudScore == null ? '-' : `${(row.cloudScore * 100).toFixed(2)}%` }}
          </template>
        </el-table-column>
        <el-table-column prop="resultMessage" label="结果说明" min-width="220" show-overflow-tooltip />
        <el-table-column prop="createTime" label="识别时间" min-width="180" />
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
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { listRecognitionRecords } from '../api/recognition'

const rows = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const filters = reactive({
  animalId: '',
  sourceType: ''
})

const matchedCount = computed(() => rows.value.filter((row) => row.matched).length)

function sourceText(sourceType) {
  if (sourceType === 'archive_upload') return '上传新图'
  if (sourceType === 'cover') return '识别封面'
  return '随手拍'
}

async function load() {
  const data = await listRecognitionRecords({
    page: page.value,
    size: size.value,
    animalId: filters.animalId || undefined,
    sourceType: filters.sourceType || undefined
  })
  rows.value = data.records || []
  total.value = data.total || 0
}

onMounted(load)
</script>

<style scoped>
.record-img,
.empty-img {
  width: 72px;
  height: 58px;
  border-radius: 10px;
}

.record-img {
  object-fit: cover;
}

.empty-img {
  display: grid;
  place-items: center;
  color: var(--muted);
  background: #e9efec;
  font-size: 12px;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}
</style>
