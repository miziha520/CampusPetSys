<template>
  <div>
    <section class="dashboard-hero">
      <div>
        <span class="status-pill">系统总览</span>
        <h1>校园动物管理总览</h1>
        <p>集中查看档案、猫舍、申请和近期动态。</p>
        <div class="hero-actions">
          <el-button type="primary" @click="$router.push('/recognize')" v-if="!user.isAdmin">随手拍识别</el-button>
          <el-button type="primary" @click="$router.push('/animals')" v-else>维护动物档案</el-button>
          <el-button plain @click="$router.push('/animals')">查看动物档案</el-button>
        </div>
      </div>
      <div class="hero-metrics">
        <div>
          <span>动物档案</span>
          <strong>{{ animalTotal }}</strong>
        </div>
        <div>
          <span>{{ user.isAdmin ? '待审核' : '我的申请' }}</span>
          <strong>{{ applicationTotal }}</strong>
        </div>
        <div>
          <span>猫舍/投喂点</span>
          <strong>{{ houseTotal }}</strong>
        </div>
      </div>
    </section>

    <div class="stat-strip four">
      <div class="stat-card">
        <span>在校动物</span>
        <strong>{{ inSchoolCount }}</strong>
        <small>当前仍在校园活动</small>
      </div>
      <div class="stat-card">
        <span>领养中</span>
        <strong>{{ adoptionCount }}</strong>
        <small>可进入详情提交申请</small>
      </div>
      <div class="stat-card">
        <span>需维护猫舍</span>
        <strong>{{ maintenanceCount }}</strong>
        <small>设备状态需跟进</small>
      </div>
      <div class="stat-card">
        <span>最近记录</span>
        <strong>{{ recentAnimals.length }}</strong>
        <small>本页展示最近档案</small>
      </div>
    </div>

    <el-row :gutter="18">
      <el-col :xs="24" :lg="14">
        <div class="panel">
          <div class="section-title">
            <h2>最近发现动物</h2>
            <el-button text type="primary" @click="$router.push('/animals')">查看全部</el-button>
          </div>
          <div class="recent-grid">
            <div v-for="animal in recentAnimals" :key="animal.id" class="recent-card" @click="$router.push(`/animals/${animal.id}`)">
              <img v-if="animal.coverImgUrl" :src="animal.coverImgUrl" />
              <div v-else class="recent-empty">暂无图片</div>
              <div>
                <strong>{{ animal.name }}</strong>
                <p>{{ animal.species || '未记录' }} · {{ animal.firstLocation || '未知位置' }}</p>
                <span :class="['status-pill', animalStatusClass(animal.status)]">{{ animal.status || '未知' }}</span>
              </div>
            </div>
            <el-empty v-if="recentAnimals.length === 0" description="暂无动物档案" />
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :lg="10">
        <div class="panel todo-panel">
          <div class="section-title">
            <h2>{{ user.isAdmin ? '待处理事项' : '我的进度' }}</h2>
            <span class="status-pill warning">{{ todoItems.length }} 项</span>
          </div>
          <div class="timeline-list">
            <div v-for="item in todoItems" :key="item.title" class="timeline-item">
              <strong>{{ item.title }}</strong>
              <span>{{ item.desc }}</span>
            </div>
          </div>
          <el-empty v-if="todoItems.length === 0" description="暂无待处理事项" />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { listAnimals } from '../api/animal'
import { listApplications, myApplications } from '../api/adoption'
import { listHouses } from '../api/house'
import { useUserStore } from '../stores/user'

const user = useUserStore()
const animals = ref([])
const animalTotal = ref(0)
const houses = ref([])
const houseTotal = ref(0)
const applications = ref([])

const recentAnimals = computed(() => animals.value.slice(0, 4))
const inSchoolCount = computed(() => animals.value.filter((item) => item.status === '在校').length)
const adoptionCount = computed(() => animals.value.filter((item) => item.status === '领养').length)
const maintenanceCount = computed(() => houses.value.filter((item) => item.deviceStatus === '需维护').length)
const applicationTotal = computed(() => applications.value.length)
const todoItems = computed(() => {
  if (user.isAdmin) {
    const pending = applications.value.filter((item) => item.status === 'pending')
    const maintenance = houses.value.filter((item) => item.deviceStatus === '需维护')
    return [
      ...pending.slice(0, 3).map((item) => ({
        title: `审核 ${item.animalName || `动物 #${item.animalId}`}`,
        desc: `${item.applicantName || '申请人'} 提交了领养申请`
      })),
      ...maintenance.slice(0, 2).map((item) => ({
        title: `${item.name} 需要维护`,
        desc: item.locationDesc || '请检查设备状态和投喂环境'
      }))
    ]
  }

  return applications.value.slice(0, 5).map((item) => ({
    title: `${item.animalName || `动物 #${item.animalId}`} 的申请`,
    desc: statusText(item.status)
  }))
})

function animalStatusClass(status) {
  if (status === '领养') return 'warning'
  if (status === '失踪') return 'danger'
  if (status === '毕业') return 'info'
  return ''
}

function statusText(status) {
  if (status === 'approved') return '申请已通过，请关注审核备注'
  if (status === 'rejected') return '申请未通过，可查看审核备注'
  return '申请正在等待管理员审核'
}

async function load() {
  const animalPage = await listAnimals({ page: 1, size: 8 })
  animals.value = animalPage.records || []
  animalTotal.value = animalPage.total || 0

  const housePage = await listHouses({ page: 1, size: 8 })
  houses.value = housePage.records || []
  houseTotal.value = housePage.total || 0

  try {
    if (user.isAdmin) {
      const applicationPage = await listApplications({ page: 1, size: 8, status: 'pending' })
      applications.value = applicationPage.records || []
    } else {
      applications.value = await myApplications()
    }
  } catch {
    applications.value = []
  }
}

onMounted(load)
</script>

<style scoped>
.dashboard-hero {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 24px;
  min-height: 350px;
  margin-bottom: 22px;
  padding: 34px;
  overflow: hidden;
  color: #fff;
  background:
    linear-gradient(90deg, rgba(18, 35, 29, 0.9) 0%, rgba(18, 35, 29, 0.62) 48%, rgba(18, 35, 29, 0.18) 100%),
    url("https://images.unsplash.com/photo-1574158622682-e40e69881006?auto=format&fit=crop&w=1600&q=85") center / cover;
  border-radius: 26px;
  box-shadow: var(--shadow-card);
}

.dashboard-hero h1 {
  max-width: 720px;
  margin: 18px 0 16px;
  font-size: clamp(34px, 5vw, 58px);
  line-height: 1.04;
  font-weight: 950;
  letter-spacing: 0;
}

.dashboard-hero p {
  max-width: 560px;
  margin: 0 0 24px;
  color: rgba(255, 255, 255, 0.82);
  line-height: 1.85;
}

.dashboard-hero .status-pill {
  background: rgba(255, 255, 255, 0.18);
  border-color: rgba(255, 255, 255, 0.28);
  color: #fff;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.hero-metrics {
  align-self: end;
  display: grid;
  grid-template-columns: repeat(3, 120px);
  gap: 10px;
}

.hero-metrics div {
  padding: 14px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 16px;
  backdrop-filter: blur(14px);
}

.hero-metrics span {
  display: block;
  color: rgba(255, 255, 255, 0.72);
  font-size: 12px;
}

.hero-metrics strong {
  display: block;
  margin-top: 6px;
  font-size: 26px;
}

.recent-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.recent-card {
  display: grid;
  grid-template-columns: 96px minmax(0, 1fr);
  gap: 12px;
  padding: 12px;
  background: var(--surface-soft);
  border: 1px solid var(--line-soft);
  border-radius: 16px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.recent-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-soft);
}

.recent-card img,
.recent-empty {
  width: 96px;
  height: 82px;
  object-fit: cover;
  border-radius: 12px;
}

.recent-empty {
  display: grid;
  place-items: center;
  color: var(--muted);
  background: #e7efeb;
  font-size: 12px;
}

.recent-card strong {
  display: block;
  color: #20372e;
  font-size: 17px;
}

.recent-card p {
  margin: 7px 0 9px;
  color: var(--muted);
  font-size: 13px;
}

.todo-panel {
  min-height: 100%;
}

@media (max-width: 1100px) {
  .dashboard-hero {
    grid-template-columns: 1fr;
  }

  .hero-metrics {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 760px) {
  .dashboard-hero {
    padding: 24px;
  }

  .hero-metrics,
  .recent-grid {
    grid-template-columns: 1fr;
  }
}
</style>
