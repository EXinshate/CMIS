<template>
  <div class="page statistics">
    <!-- 项目全程流程引导 · 建筑工程材料进场验收登记与检测报告关联系统 -->
    <ProjectFlowGuide current="F8" />

    <!-- 筛选区 -->
    <el-card shadow="never" class="filter-bar page-card">
      <el-form :inline="true">
        <el-form-item label="工程项目">
          <el-select v-model="query.projectId" placeholder="全部项目" clearable style="width: 220px" @change="loadAll">
            <el-option v-for="p in projects" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Refresh" @click="loadAll">刷新</el-button>
        </el-form-item>
        <el-form-item>
          <el-tag type="info" effect="plain" size="small">实时数据 · 每 60 秒自动刷新</el-tag>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 概览指标卡 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6" :md="4" v-for="(card, i) in overviewCards" :key="i">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '16px' }">
          <el-icon class="sm-icon" :color="card.color">
            <component :is="card.icon" />
          </el-icon>
          <div class="sm-label">{{ card.label }}</div>
          <div class="sm-value" :style="{ color: card.color }">
            <span v-if="card.value != null">{{ card.value }}</span>
            <span v-else>-</span>
            <small v-if="card.unit" class="sm-unit">{{ card.unit }}</small>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区第一行 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-h"><el-icon><Histogram /></el-icon><span>📊 材料合格率分布</span></div>
          </template>
          <div ref="passRateChartRef" class="chart" v-loading="loading.passRate" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-h"><el-icon><DataLine /></el-icon><span>📈 月度检测趋势</span></div>
          </template>
          <div ref="trendChartRef" class="chart" v-loading="loading.trend" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区第二行 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-h"><el-icon><PieChart /></el-icon><span>🥧 报告结论分布</span></div>
          </template>
          <div ref="pieChartRef" class="chart" v-loading="loading.overview" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-h"><el-icon><OfficeBuilding /></el-icon><span>🏗️ 项目送检情况 Top</span></div>
          </template>
          <div ref="projectChartRef" class="chart" v-loading="loading.project" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区第三行 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-h"><el-icon><Avatar /></el-icon><span>🤝 供应商合格率排名</span></div>
          </template>
          <div ref="supplierChartRef" class="chart" v-loading="loading.supplier" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-h"><el-icon><Goods /></el-icon><span>📋 材料明细</span></div>
          </template>
          <el-table v-loading="loading.passRate" :data="passRateList" border size="small" max-height="320">
            <el-table-column prop="materialName" label="材料" min-width="140" />
            <el-table-column prop="totalInspections" label="送检数" width="80" align="right" />
            <el-table-column prop="qualifiedCount" label="合格" width="80" align="right">
              <template #default="{ row }">
                <span style="color: #67c23a; font-weight:bold">{{ row.qualifiedCount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="unqualifiedCount" label="不合格" width="80" align="right">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight:bold">{{ row.unqualifiedCount }}</span>
              </template>
            </el-table-column>
            <el-table-column label="合格率" width="120" align="right">
              <template #default="{ row }">
                <el-progress :percentage="row.passRate != null ? Number(row.passRate) : 0" :stroke-width="14" :status="getRateStatus(row.passRate)" />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import {
  Refresh, Histogram, DataLine, PieChart, OfficeBuilding, Avatar, Goods,
  Document, List, Files, Warning, TrendCharts
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getOverview, getMaterialPassRate, getMonthlyTrend } from '@/api/statistics'
import { projectApi } from '@/api/basicdata'
import { reportApi } from '@/api/report'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'

const projects = ref([])
const query = reactive({ projectId: null })

const loading = reactive({
  overview: false, passRate: false, trend: false, project: false, supplier: false
})

const overview = ref({})
const passRateList = ref([])
const trendList = ref([])
const projectStats = ref([])
const supplierStats = ref([])

const passRateChartRef = ref(null)
const trendChartRef = ref(null)
const pieChartRef = ref(null)
const projectChartRef = ref(null)
const supplierChartRef = ref(null)

let passRateChart, trendChart, pieChart, projectChart, supplierChart

const overviewCards = computed(() => {
  const o = overview.value || {}
  return [
    { label: '进场单', value: o.totalAcceptanceOrders, unit: '单', color: '#1e3c72', icon: Document },
    { label: '取样任务', value: o.totalSamplingTasks, unit: '次', color: '#409eff', icon: List },
    { label: '检测报告', value: o.totalReports, unit: '份', color: '#67c23a', icon: Files },
    { label: '合格数', value: o.qualifiedReports, unit: '份', color: '#67c23a', icon: DataLine },
    { label: '不合格数', value: o.unqualifiedReports, unit: '份', color: '#f56c6c', icon: Warning },
    {
      label: '综合合格率', value: o.passRate != null ? Number(o.passRate).toFixed(2) : null,
      unit: '%', color: '#e6a23c', icon: TrendCharts
    },
    { label: '复检工单', value: o.totalRecheckTasks, unit: '单', color: '#909399', icon: Refresh }
  ]
})

const getRateStatus = rate => {
  const r = Number(rate || 0)
  if (r >= 95) return 'success'
  if (r >= 80) return ''
  return 'exception'
}

const loadAll = () => {
  loadOverview()
  loadPassRate()
  loadTrend()
  loadProjectStats()
  loadSupplierStats()
}

const loadOverview = async () => {
  loading.overview = true
  try {
    const res = await getOverview({ projectId: query.projectId || undefined })
    overview.value = res.data || {}
    nextTick(() => renderPie())
  } catch (e) { overview.value = {} }
  finally { loading.overview = false }
}

const loadPassRate = async () => {
  loading.passRate = true
  try {
    const res = await getMaterialPassRate({ projectId: query.projectId || undefined })
    passRateList.value = res.data || []
    nextTick(() => renderPassRate())
  } catch (e) { passRateList.value = [] }
  finally { loading.passRate = false }
}

const loadTrend = async () => {
  loading.trend = true
  try {
    const res = await getMonthlyTrend({ projectId: query.projectId || undefined })
    trendList.value = res.data || []
    nextTick(() => renderTrend())
  } catch (e) { trendList.value = [] }
  finally { loading.trend = false }
}

const loadProjectStats = async () => {
  loading.project = true
  try {
    // 从报告中按项目聚合（前端聚合，避免后端加新接口）
    const res = await reportApi.page({ page: 1, size: 1000, projectId: query.projectId || undefined })
    const list = res.data?.records || []
    const map = new Map()
    list.forEach(r => {
      const k = r.projectName || '未命名项目'
      if (!map.has(k)) map.set(k, { name: k, total: 0, qualified: 0, unqualified: 0 })
      const v = map.get(k)
      v.total++
      if (r.conclusion === 'QUALIFIED') v.qualified++
      else if (r.conclusion === 'UNQUALIFIED') v.unqualified++
    })
    projectStats.value = Array.from(map.values())
      .map(x => ({
        ...x,
        passRate: x.total > 0 ? Number((x.qualified * 100 / x.total).toFixed(2)) : 0
      }))
      .sort((a, b) => b.total - a.total)
      .slice(0, 10)
    nextTick(() => renderProject())
  } catch (e) { projectStats.value = [] }
  finally { loading.project = false }
}

const loadSupplierStats = async () => {
  loading.supplier = true
  try {
    const res = await reportApi.page({ page: 1, size: 1000, projectId: query.projectId || undefined })
    const list = res.data?.records || []
    const map = new Map()
    list.forEach(r => {
      const k = r.supplierName || '未指定供应商'
      if (!map.has(k)) map.set(k, { name: k, total: 0, qualified: 0, unqualified: 0 })
      const v = map.get(k)
      v.total++
      if (r.conclusion === 'QUALIFIED') v.qualified++
      else if (r.conclusion === 'UNQUALIFIED') v.unqualified++
    })
    supplierStats.value = Array.from(map.values())
      .map(x => ({
        ...x,
        passRate: x.total > 0 ? Number((x.qualified * 100 / x.total).toFixed(2)) : 0
      }))
      .sort((a, b) => a.passRate - b.passRate) // 升序，合格率低的排前
    nextTick(() => renderSupplier())
  } catch (e) { supplierStats.value = [] }
  finally { loading.supplier = false }
}

const renderPassRate = () => {
  if (!passRateChartRef.value) return
  if (!passRateChart) passRateChart = echarts.init(passRateChartRef.value)
  const top = (passRateList.value || []).slice(0, 10)
  passRateChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['送检数', '合格率'], top: 0 },
    grid: { left: 50, right: 50, top: 40, bottom: 60 },
    xAxis: {
      type: 'category',
      data: top.map(t => t.materialName),
      axisLabel: { rotate: 25, interval: 0, fontSize: 11 }
    },
    yAxis: [
      { type: 'value', name: '次数' },
      { type: 'value', name: '合格率(%)', max: 100, position: 'right' }
    ],
    series: [
      {
        name: '送检数', type: 'bar', barWidth: 16,
        itemStyle: { color: '#5470c6', borderRadius: [4, 4, 0, 0] },
        data: top.map(t => t.totalInspections)
      },
      {
        name: '合格率', type: 'line', yAxisIndex: 1, smooth: true,
        itemStyle: { color: '#67c23a' },
        lineStyle: { width: 2 },
        data: top.map(t => Number(t.passRate || 0))
      }
    ]
  })
}

const renderTrend = () => {
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)
  const months = (trendList.value || []).map(t => t.month)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['进场单', '送检报告', '不合格'], top: 0 },
    grid: { left: 50, right: 30, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: months },
    yAxis: { type: 'value' },
    series: [
      { name: '进场单', type: 'line', smooth: true, itemStyle: { color: '#1e3c72' }, data: trendList.value.map(t => t.acceptanceCount) },
      { name: '送检报告', type: 'line', smooth: true, itemStyle: { color: '#409eff' }, data: trendList.value.map(t => t.reportCount) },
      { name: '不合格', type: 'bar', barWidth: 12, itemStyle: { color: '#f56c6c' }, data: trendList.value.map(t => t.unqualifiedCount) }
    ]
  })
}

const renderPie = () => {
  if (!pieChartRef.value) return
  if (!pieChart) pieChart = echarts.init(pieChartRef.value)
  const o = overview.value || {}
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [{
      name: '报告结论',
      type: 'pie',
      radius: ['45%', '70%'],
      avoidLabelOverlap: true,
      label: { formatter: '{b}\n{d}%' },
      data: [
        { value: o.qualifiedReports || 0, name: '合格', itemStyle: { color: '#67c23a' } },
        { value: o.unqualifiedReports || 0, name: '不合格', itemStyle: { color: '#f56c6c' } },
        { value: Math.max((o.totalReports || 0) - (o.qualifiedReports || 0) - (o.unqualifiedReports || 0), 0), name: '检测中', itemStyle: { color: '#909399' } }
      ]
    }]
  })
}

const renderProject = () => {
  if (!projectChartRef.value) return
  if (!projectChart) projectChart = echarts.init(projectChartRef.value)
  const data = projectStats.value
  projectChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['送检', '合格', '不合格'], top: 0 },
    grid: { left: 50, right: 30, top: 40, bottom: 80 },
    xAxis: {
      type: 'category',
      data: data.map(d => d.name.length > 10 ? d.name.slice(0, 10) + '...' : d.name),
      axisLabel: { rotate: 30, fontSize: 11 }
    },
    yAxis: { type: 'value', name: '次数' },
    series: [
      { name: '送检', type: 'bar', barWidth: 12, itemStyle: { color: '#409eff' }, data: data.map(d => d.total) },
      { name: '合格', type: 'bar', barWidth: 12, itemStyle: { color: '#67c23a' }, data: data.map(d => d.qualified) },
      { name: '不合格', type: 'bar', barWidth: 12, itemStyle: { color: '#f56c6c' }, data: data.map(d => d.unqualified) }
    ]
  })
}

const renderSupplier = () => {
  if (!supplierChartRef.value) return
  if (!supplierChart) supplierChart = echarts.init(supplierChartRef.value)
  const data = supplierStats.value
  supplierChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 60, right: 50, top: 20, bottom: 60 },
    xAxis: {
      type: 'value', name: '合格率(%)', max: 100,
      axisLabel: { formatter: '{value}%' }
    },
    yAxis: {
      type: 'category',
      data: data.map(d => d.name.length > 10 ? d.name.slice(0, 10) + '...' : d.name).reverse(),
      axisLabel: { fontSize: 11 }
    },
    series: [{
      name: '合格率',
      type: 'bar',
      barWidth: 14,
      data: data.map(d => ({
        value: d.passRate,
        itemStyle: {
          color: d.passRate >= 95 ? '#67c23a' : d.passRate >= 80 ? '#e6a23c' : '#f56c6c',
          borderRadius: [0, 4, 4, 0]
        }
      })).reverse(),
      label: { show: true, position: 'right', formatter: '{c}%', fontSize: 11 }
    }]
  })
}

const onResize = () => {
  passRateChart?.resize()
  trendChart?.resize()
  pieChart?.resize()
  projectChart?.resize()
  supplierChart?.resize()
}

const loadDicts = async () => {
  try { const r = await projectApi.list(); projects.value = r.data || [] } catch (e) {}
}

let timer = null
onMounted(() => {
  loadDicts()
  loadAll()
  window.addEventListener('resize', onResize)
  // 60秒自动刷新
  timer = setInterval(loadAll, 60_000)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  passRateChart?.dispose()
  trendChart?.dispose()
  pieChart?.dispose()
  projectChart?.dispose()
  supplierChart?.dispose()
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.statistics { padding: 0; }
.filter-bar { margin-bottom: 12px; }
.filter-bar :deep(.el-card__body) { padding-bottom: 0; }
.sm-unit { font-size: 12px; color: #909399; margin-left: 4px; font-weight: normal; }
.card-h { font-weight: bold; font-size: 14px; }
.chart { width: 100%; height: 360px; }
</style>
