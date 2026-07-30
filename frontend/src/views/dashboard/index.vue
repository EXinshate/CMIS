<template>
  <div class="dashboard">
    <!-- 欢迎条 -->
    <el-card shadow="never" class="welcome-card">
      <div class="welcome-row">
        <div class="welcome-text">
          <h2>👋 您好，{{ userStore.userInfo?.realName || userStore.userInfo?.username || '系统管理员' }}</h2>
          <p>欢迎进入 <strong>建筑工程材料进场验收登记与检测报告关联系统</strong>。今日是 {{ today }}，祝您工作顺利！</p>
        </div>
        <div class="welcome-tags">
          <el-tag v-for="r in (userStore.userInfo?.roles || [])" :key="r" effect="plain" type="info" size="large">
            {{ roleLabel(r) }}
          </el-tag>
          <el-tag v-if="!userStore.userInfo?.roles?.length" effect="plain" type="info" size="large">系统管理员</el-tag>
        </div>
      </div>
    </el-card>

    <!-- 核心指标卡 -->
    <el-row :gutter="12" v-loading="loading">
      <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="(c, i) in cards" :key="i">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" :style="{ background: c.bg }">
            <el-icon :size="22"><component :is="c.icon" /></el-icon>
          </div>
          <div class="stat-body">
            <div class="stat-title">{{ c.label }}</div>
            <div class="stat-value" :style="{ color: c.color }">
              <span v-if="c.value != null">{{ c.value }}</span>
              <span v-else>-</span>
              <small v-if="c.unit" class="unit">{{ c.unit }}</small>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第二行：快捷入口 + 业务流转概览 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :xs="24" :md="8">
        <el-card shadow="hover" class="box-card">
          <template #header>
            <div class="card-h">
              <el-icon><Promotion /></el-icon>
              <span>🚀 业务快捷入口</span>
            </div>
          </template>
          <div class="quick-grid">
            <el-button type="primary" plain class="qa" @click="$router.push('/acceptance')">
              <el-icon><DocumentChecked /></el-icon><span>新建验收单</span>
            </el-button>
            <el-button type="success" plain class="qa" @click="$router.push('/sampling')">
              <el-icon><List /></el-icon><span>取样送检</span>
            </el-button>
            <el-button type="warning" plain class="qa" @click="$router.push('/reports')">
              <el-icon><Files /></el-icon><span>登记报告</span>
            </el-button>
            <el-button type="danger" plain class="qa" @click="$router.push('/recheck')">
              <el-icon><Warning /></el-icon><span>复检发起</span>
            </el-button>
            <el-button type="info" plain class="qa" @click="$router.push('/trace')">
              <el-icon><Search /></el-icon><span>质量追溯</span>
            </el-button>
            <el-button plain class="qa" @click="$router.push('/statistics')">
              <el-icon><Histogram /></el-icon><span>数据大屏</span>
            </el-button>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="16">
        <el-card shadow="hover" class="box-card">
          <template #header>
            <div class="card-h">
              <el-icon><DataLine /></el-icon>
              <span>📈 业务状态流转概览</span>
              <el-button link type="primary" :icon="Refresh" class="ml-auto" @click="loadAll">刷新</el-button>
            </div>
          </template>
          <el-row :gutter="12">
            <el-col :span="8">
              <div class="biz-stat">
                <div class="biz-label">验收单</div>
                <div class="biz-row">
                  <span class="biz-key">待审核</span>
                  <el-tag type="warning" size="small">{{ accStatus.PENDING_AUDIT }}</el-tag>
                </div>
                <div class="biz-row">
                  <span class="biz-key">已通过</span>
                  <el-tag type="success" size="small">{{ accStatus.PASSED }}</el-tag>
                </div>
                <div class="biz-row">
                  <span class="biz-key">已退回</span>
                  <el-tag type="danger" size="small">{{ accStatus.REJECTED }}</el-tag>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="biz-stat">
                <div class="biz-label">取样任务</div>
                <div class="biz-row">
                  <span class="biz-key">待取样</span>
                  <el-tag type="warning" size="small">{{ smpStatus.PENDING_SAMPLE }}</el-tag>
                </div>
                <div class="biz-row">
                  <span class="biz-key">已取样</span>
                  <el-tag type="primary" size="small">{{ smpStatus.SAMPLED }}</el-tag>
                </div>
                <div class="biz-row">
                  <span class="biz-key">已送检</span>
                  <el-tag type="info" size="small">{{ smpStatus.SENT }}</el-tag>
                </div>
                <div class="biz-row">
                  <span class="biz-key">已接收</span>
                  <el-tag type="success" size="small">{{ smpStatus.LAB_RECEIVED }}</el-tag>
                </div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="biz-stat">
                <div class="biz-label">检测报告</div>
                <div class="biz-row">
                  <span class="biz-key">合格</span>
                  <el-tag type="success" size="small">{{ reportStatus.QUALIFIED }}</el-tag>
                </div>
                <div class="biz-row">
                  <span class="biz-key">不合格</span>
                  <el-tag type="danger" size="small">{{ reportStatus.UNQUALIFIED }}</el-tag>
                </div>
                <div class="biz-row">
                  <span class="biz-key">检测中</span>
                  <el-tag type="info" size="small">{{ reportStatus.PENDING }}</el-tag>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第三行：最近业务 + 项目 TOP -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :xs="24" :md="14">
        <el-card shadow="hover" class="box-card">
          <template #header>
            <div class="card-h">
              <el-icon><Files /></el-icon>
              <span>📝 最近检测报告</span>
              <el-link type="primary" underline="never" @click="$router.push('/reports')" class="ml-auto">查看全部</el-link>
            </div>
          </template>
          <el-table :data="latestReports" v-loading="loadingRecent" size="small" border stripe max-height="360" empty-text="暂无报告">
            <el-table-column prop="reportNo" label="报告编号" width="170" />
            <el-table-column prop="projectName" label="项目" min-width="160" show-overflow-tooltip />
            <el-table-column prop="materialName" label="材料" width="120" show-overflow-tooltip />
            <el-table-column prop="reportDate" label="日期" width="110" align="center" />
            <el-table-column label="结论" width="90" align="center">
              <template #default="{ row }">
                <el-tag :type="conclType(row.conclusion)" size="small">{{ conclLabel(row.conclusion) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="10">
        <el-card shadow="hover" class="box-card">
          <template #header>
            <div class="card-h">
              <el-icon><OfficeBuilding /></el-icon>
              <span>🏗️ 在建项目</span>
              <el-link type="primary" underline="never" @click="$router.push('/basicdata/project')" class="ml-auto">管理</el-link>
            </div>
          </template>
          <el-table :data="activeProjects" v-loading="loadingProject" size="small" border stripe max-height="360" empty-text="暂无项目">
            <el-table-column prop="code" label="项目编号" width="150" />
            <el-table-column prop="name" label="项目名称" min-width="180" show-overflow-tooltip />
            <el-table-column label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)" size="small">{{ row.status || '-' }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 第四行：演示流程 -->
    <el-card shadow="never" style="margin-top: 16px" class="demo-flow">
      <template #header>
        <div class="card-h">
          <el-icon><Promotion /></el-icon>
          <span>📖 业务流程演示路径</span>
        </div>
      </template>
      <el-steps :active="6" align-center finish-status="success">
        <el-step title="F1 基础数据" description="维护项目/供应商/材料/检测机构" />
        <el-step title="F2 进场验收" description="登记验收单并审核" />
        <el-step title="F3 取样送检" description="从验收单自动生成" />
        <el-step title="F4 报告登记" description="实验室录入结论" />
        <el-step title="F5 报告关联" description="多维报告交叉关联" />
        <el-step title="F6 加倍复检" description="不合格时启动复检" />
        <el-step title="F7 质量追溯" description="一码追溯完整链路" />
      </el-steps>
      <el-alert type="success" :closable="false" show-icon style="margin-top: 16px">
        <template #title>
          <span>建议演示路径：登录 → F1 创建数据 → F2 验收单 → F3 取样 → F4 报告 → F5 关联 → F7 追溯</span>
        </template>
      </el-alert>
    </el-card>

    <!-- 底部：系统信息 -->
    <el-card shadow="never" class="sys-info">
      <el-descriptions :column="4" border size="small">
        <el-descriptions-item label="系统名称">建筑工程材料进场验收登记与检测报告关联系统</el-descriptions-item>
        <el-descriptions-item label="版本号">v0.1.0-SNAPSHOT</el-descriptions-item>
        <el-descriptions-item label="后端架构">Spring Boot 3 + Java 17</el-descriptions-item>
        <el-descriptions-item label="数据存储">MySQL 8.0 + Redis</el-descriptions-item>
        <el-descriptions-item label="前端技术">Vue 3 + Element Plus + ECharts</el-descriptions-item>
        <el-descriptions-item label="演示账号">admin / admin123</el-descriptions-item>
        <el-descriptions-item label="操作手册">F1 基础数据 → F2~F6 业务流程 → F7 追溯 → F8 统计</el-descriptions-item>
        <el-descriptions-item label="实时数据">每 60 秒自动刷新</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Document, Box, OfficeBuilding, Promotion, Histogram, TrendCharts,
  Promotion as PromotionIcon, Files, List, Warning, DataLine, DataAnalysis, Search,
  Refresh
} from '@element-plus/icons-vue'
import { getOverview } from '@/api/statistics'
import { reportApi } from '@/api/report'
import { acceptanceApi } from '@/api/acceptance'
import { samplingApi } from '@/api/sampling'
import { projectApi } from '@/api/basicdata'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const loadingRecent = ref(false)
const loadingProject = ref(false)

const overview = ref({})
const latestReports = ref([])
const activeProjects = ref([])

const accStatus = ref({ PENDING_AUDIT: 0, PASSED: 0, REJECTED: 0 })
const smpStatus = ref({ PENDING_SAMPLE: 0, SAMPLED: 0, SENT: 0, LAB_RECEIVED: 0 })
const reportStatus = ref({ QUALIFIED: 0, UNQUALIFIED: 0, PENDING: 0 })

const today = new Date().toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })

const roleLabel = r => ({
  ADMIN: '系统管理员', SUPERVISOR: '项目监理', MATERIAL: '材料员',
  TESTER: '检测员', CLERK: '业务员'
}[r] || r)

const conclType = c => ({ QUALIFIED: 'success', UNQUALIFIED: 'danger', PENDING: 'info' }[c] || 'info')
const conclLabel = c => ({ QUALIFIED: '合格', UNQUALIFIED: '不合格', PENDING: '检测中' }[c] || c || '-')
const statusType = s => ({ '在建': 'primary', '完工': 'success', '停工': 'danger' }[s] || 'info')

const cards = computed(() => {
  const o = overview.value || {}
  return [
    { label: '进场单', value: o.totalAcceptanceOrders, unit: '单', color: '#1e3c72', bg: '#e6f0fa', icon: Document },
    { label: '取样任务', value: o.totalSamplingTasks, unit: '次', color: '#409eff', bg: '#ecf5ff', icon: List },
    { label: '检测报告', value: o.totalReports, unit: '份', color: '#67c23a', bg: '#f0f9eb', icon: Files },
    { label: '合格数', value: o.qualifiedReports, unit: '份', color: '#67c23a', bg: '#f0f9eb', icon: DataLine },
    { label: '不合格数', value: o.unqualifiedReports, unit: '份', color: '#f56c6c', bg: '#fef0f0', icon: Warning },
    {
      label: '综合合格率', value: o.passRate != null ? Number(o.passRate).toFixed(2) : null,
      unit: '%', color: '#e6a23c', bg: '#fdf6ec', icon: TrendCharts
    },
    { label: '复检工单', value: o.totalRecheckTasks, unit: '单', color: '#909399', bg: '#f4f4f5', icon: PromotionIcon }
  ]
})

const loadOverview = async () => {
  loading.value = true
  try {
    const res = await getOverview()
    overview.value = res.data || {}
  } catch (e) {
    overview.value = {}
  } finally { loading.value = false }
}

const loadRecentReports = async () => {
  loadingRecent.value = true
  try {
    const res = await reportApi.page({ page: 1, size: 6 })
    latestReports.value = res.data?.records || []
  } catch (e) { latestReports.value = [] }
  finally { loadingRecent.value = false }
}

const loadActiveProjects = async () => {
  loadingProject.value = true
  try {
    const res = await projectApi.list()
    activeProjects.value = (res.data || []).filter(p => p.status === '在建').slice(0, 6)
  } catch (e) { activeProjects.value = [] }
  finally { loadingProject.value = false }
}

const countAccStatus = async () => {
  try {
    const all = await acceptanceApi.page({ page: 1, size: 1000 })
    const records = all.data?.records || []
    accStatus.value.PENDING_AUDIT = records.filter(x => x.status === 'PENDING_AUDIT').length
    accStatus.value.PASSED = records.filter(x => x.status === 'PASSED').length
    accStatus.value.REJECTED = records.filter(x => x.status === 'REJECTED').length
  } catch (e) {}
}

const countSmpStatus = async () => {
  try {
    const all = await samplingApi.page({ page: 1, size: 1000 })
    const records = all.data?.records || []
    smpStatus.value = {
      PENDING_SAMPLE: records.filter(x => x.status === 'PENDING_SAMPLE').length,
      SAMPLED: records.filter(x => x.status === 'SAMPLED').length,
      SENT: records.filter(x => x.status === 'SENT').length,
      LAB_RECEIVED: records.filter(x => x.status === 'LAB_RECEIVED').length
    }
  } catch (e) {}
}

const countReportStatus = async () => {
  try {
    const all = await reportApi.page({ page: 1, size: 1000 })
    const records = all.data?.records || []
    reportStatus.value = {
      QUALIFIED: records.filter(x => x.conclusion === 'QUALIFIED').length,
      UNQUALIFIED: records.filter(x => x.conclusion === 'UNQUALIFIED').length,
      PENDING: records.filter(x => x.conclusion === 'PENDING').length
    }
  } catch (e) {}
}

const loadAll = () => {
  loadOverview()
  loadRecentReports()
  loadActiveProjects()
  countAccStatus()
  countSmpStatus()
  countReportStatus()
}

let timer = null
onMounted(() => {
  loadAll()
  // 60 秒自动刷新
  timer = setInterval(loadAll, 60_000)
})
onBeforeUnmount(() => { if (timer) clearInterval(timer) })
</script>

<style scoped>
.dashboard { padding: 0; }
.welcome-card { margin-bottom: 12px; background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%); color: #fff; border: none; }
.welcome-card :deep(.el-card__body) { padding: 18px 22px; }
.welcome-row { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; }
.welcome-text h2 { margin: 0; color: #fff; font-size: 20px; }
.welcome-text p { margin: 6px 0 0; color: #c9d6ee; font-size: 13px; }
.welcome-tags { display: flex; gap: 8px; flex-wrap: wrap; }
.welcome-tags :deep(.el-tag) { background: rgba(255,255,255,0.15); border-color: rgba(255,255,255,0.3); color: #fff; }

.stat-card { border-radius: 8px; display: flex; margin-bottom: 12px; }
.stat-card :deep(.el-card__body) { display: flex; align-items: center; gap: 14px; padding: 18px; }
.stat-icon {
  width: 48px; height: 48px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center;
  color: #fff;
  flex-shrink: 0;
}
.stat-body { flex: 1; min-width: 0; }
.stat-title { color: #909399; font-size: 13px; }
.stat-value { font-size: 24px; font-weight: bold; margin-top: 4px; }
.stat-value .unit { font-size: 12px; color: #909399; margin-left: 4px; font-weight: normal; }

.box-card { border-radius: 8px; }
.card-h { display: flex; align-items: center; gap: 6px; font-weight: bold; color: #303133; }
.card-h .el-icon { color: #1e3c72; }
.ml-auto { margin-left: auto; }

.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}
.qa {
  display: flex; align-items: center; justify-content: center; gap: 8px;
  height: 60px; font-size: 14px; font-weight: bold;
}
.qa span { margin-left: 4px; }

.biz-stat { padding: 10px; background: #fafafa; border-radius: 6px; height: 100%; }
.biz-label { font-weight: bold; color: #303133; margin-bottom: 8px; }
.biz-row { display: flex; justify-content: space-between; align-items: center; padding: 4px 0; }
.biz-key { color: #606266; font-size: 13px; }

.demo-flow { border-radius: 8px; }
.sys-info { margin-top: 16px; border-radius: 8px; }
</style>
