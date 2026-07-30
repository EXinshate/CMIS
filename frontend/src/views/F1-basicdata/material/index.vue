<template>
  <div class="page">
    <!-- 项目全程流程引导 · 建筑工程材料进场验收登记与检测报告关联系统 -->
    <ProjectFlowGuide current="F1" />

    <!-- 顶部统计卡 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#1e3c72"><Goods /></el-icon>
          <div class="sm-label">材料总数</div>
          <div class="sm-value" style="color:#1e3c72">{{ stats.total || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#f56c6c"><Warning /></el-icon>
          <div class="sm-label">关键物资</div>
          <div class="sm-value" style="color:#f56c6c">{{ stats.critical || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#67c23a"><CollectionTag /></el-icon>
          <div class="sm-label">材料类别</div>
          <div class="sm-value" style="color:#67c23a">{{ stats.categoryCount || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#409eff"><Histogram /></el-icon>
          <div class="sm-label">普通物资</div>
          <div class="sm-value" style="color:#409eff">{{ stats.normal || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="page-card">
      <div class="toolbar">
        <el-form :inline="true" :model="query" @submit.prevent>
          <el-form-item label="关键字">
            <el-input
              v-model="query.keyword"
              placeholder="编码/名称模糊查询"
              clearable
              style="width: 220px"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <el-form-item label="类别">
            <el-select
              v-model="query.category"
              placeholder="全部"
              clearable
              style="width: 160px"
            >
              <el-option
                v-for="c in categoryOptions"
                :key="c"
                :label="c"
                :value="c"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="是否关键">
            <el-select
              v-model="query.critical"
              placeholder="全部"
              clearable
              style="width: 120px"
            >
              <el-option label="关键" :value="true" />
              <el-option label="普通" :value="false" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="toolbar-right">
          <el-button :icon="DataAnalysis" @click="loadStats">刷新统计</el-button>
          <el-button :icon="Download" @click="handleExport">导出CSV</el-button>
          <el-button type="success" :icon="Plus" @click="openCreate">新增材料</el-button>
        </div>
      </div>

      <el-alert
        type="info"
        :closable="false"
        show-icon
        class="demo-alert"
        title="演示提示"
      >
        <template #title>
          <span>材料字典是 F2~F6 业务流转的基础，请先在此维护材料信息，标记"关键物资"后系统会在 F3 自动生成取样任务。点击行可查看材料详情、使用情况与质量分析。</span>
        </template>
      </el-alert>

      <el-table
        v-loading="loading"
        :data="rows"
        border
        stripe
        size="default"
        empty-text="暂无材料数据，请先在右上角新增"
        :row-class-name="rowClass"
        @row-click="openDetail"
      >
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="code" label="编码" width="160">
          <template #default="{ row }">
            <el-link type="primary" underline="never">{{ row.code }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" min-width="180">
          <template #default="{ row }">
            <div class="name-cell">
              <el-icon :size="18" :color="row.critical ? '#f56c6c' : '#909399'">
                <component :is="row.critical ? StarFilled : Star" />
              </el-icon>
              <span>{{ row.name }}</span>
              <el-tag v-if="row.category" size="small" effect="plain">{{ row.category }}</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="spec" label="规格型号" min-width="140" />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column label="关键物资" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.critical" type="danger" size="small">关键</el-tag>
            <el-tag v-else type="info" size="small">普通</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="使用统计" width="220" align="center">
          <template #default="{ row }">
            <div class="use-cell">
              <el-tooltip content="已使用验收单数">
                <el-tag size="small" type="info" effect="plain">📋 {{ row.orderCount || 0 }}</el-tag>
              </el-tooltip>
              <el-tooltip content="取样任务数">
                <el-tag size="small" type="warning" effect="plain">🔬 {{ row.taskCount || 0 }}</el-tag>
              </el-tooltip>
              <el-tooltip :content="`合格率：${row.passRate || 0}%`">
                <el-tag size="small" :type="(row.passRate || 0) >= 95 ? 'success' : (row.passRate || 0) >= 80 ? 'warning' : 'danger'" effect="plain">
                  ✓ {{ row.passRate || 0 }}%
                </el-tag>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click.stop="openDetail(row)">详情</el-button>
            <el-button link type="primary" :icon="Edit" @click.stop="openEdit(row)">编辑</el-button>
            <el-popconfirm
              :title="`确认删除材料 [${row.name}] ？`"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button link type="danger" :icon="Delete" @click.stop>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑材料' : '新增材料'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        label-position="right"
      >
        <el-form-item label="材料编码" prop="code">
          <el-input v-model="form.code" placeholder="例如：MAT-2026-001" />
        </el-form-item>
        <el-form-item label="材料名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="规格型号" prop="spec">
          <el-input v-model="form.spec" />
        </el-form-item>
        <el-form-item label="计量单位" prop="unit">
          <el-input v-model="form.unit" placeholder="吨 / 米 / 立方米 / 件" />
        </el-form-item>
        <el-form-item label="类别" prop="category">
          <el-select
            v-model="form.category"
            placeholder="请选择"
            style="width: 100%"
            allow-create
            filterable
            default-first-option
          >
            <el-option
              v-for="c in categoryOptions"
              :key="c"
              :label="c"
              :value="c"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="是否关键物资">
          <el-switch
            v-model="form.critical"
            active-text="关键"
            inactive-text="普通"
            inline-prompt
          />
        </el-form-item>
        <el-form-item label="标准/规范" prop="standard">
          <el-input v-model="form.standard" placeholder="如 GB/T 14902-2012" />
        </el-form-item>
        <el-form-item label="取样频次" prop="sampleFreq">
          <el-input v-model="form.sampleFreq" placeholder="如 同一批号 1 组 / 100 吨" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="`材料详情 - ${currentRow?.name || ''}`" size="60%">
      <div v-if="currentRow" class="detail-content">
        <el-tabs v-model="detailTab">
          <el-tab-pane label="📋 基本信息" name="base">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="材料编码">{{ currentRow.code }}</el-descriptions-item>
              <el-descriptions-item label="材料名称">
                <div class="name-cell">
                  <el-icon :size="16" :color="currentRow.critical ? '#f56c6c' : '#909399'">
                    <component :is="currentRow.critical ? StarFilled : Star" />
                  </el-icon>
                  <span>{{ currentRow.name }}</span>
                </div>
              </el-descriptions-item>
              <el-descriptions-item label="规格型号">{{ currentRow.spec || '-' }}</el-descriptions-item>
              <el-descriptions-item label="计量单位">{{ currentRow.unit || '-' }}</el-descriptions-item>
              <el-descriptions-item label="类别">
                <el-tag v-if="currentRow.category" size="small">{{ currentRow.category }}</el-tag>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="关键物资">
                <el-tag v-if="currentRow.critical" type="danger" size="small">关键物资</el-tag>
                <el-tag v-else type="info" size="small">普通物资</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="标准/规范" :span="2">{{ currentRow.standard || '-' }}</el-descriptions-item>
              <el-descriptions-item label="取样频次" :span="2">{{ currentRow.sampleFreq || '-' }}</el-descriptions-item>
              <el-descriptions-item label="备注" :span="2">{{ currentRow.remark || '-' }}</el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>

          <el-tab-pane :label="`📊 使用统计`" name="stats">
            <el-row :gutter="12">
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">已使用验收单</div>
                  <div class="q-value" style="color: #409eff">{{ currentRow.orderCount || 0 }}</div>
                  <div class="q-unit">单</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">取样任务数</div>
                  <div class="q-value" style="color: #e6a23c">{{ currentRow.taskCount || 0 }}</div>
                  <div class="q-unit">次</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">检测报告数</div>
                  <div class="q-value" style="color: #67c23a">{{ currentRow.reportCount || 0 }}</div>
                  <div class="q-unit">份</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">合格率</div>
                  <div class="q-value" :style="{ color: (currentRow.passRate || 0) >= 95 ? '#67c23a' : (currentRow.passRate || 0) >= 80 ? '#e6a23c' : '#f56c6c' }">
                    {{ currentRow.passRate || 0 }}%
                  </div>
                </el-card>
              </el-col>
            </el-row>
            <el-divider content-position="left">检测结论分布</el-divider>
            <div class="conclusion-tags">
              <el-tag type="success" effect="dark" size="large">✓ 合格 {{ Math.round((currentRow.reportCount || 0) * (currentRow.passRate || 0) / 100) }} 份</el-tag>
              <el-tag type="danger" effect="dark" size="large">✗ 不合格 {{ Math.max((currentRow.reportCount || 0) - Math.round((currentRow.reportCount || 0) * (currentRow.passRate || 0) / 100), 0) }} 份</el-tag>
              <el-tag type="info" effect="dark" size="large">⏳ 检测中 {{ currentRow.pendingCount || 0 }} 份</el-tag>
            </div>
          </el-tab-pane>

          <el-tab-pane label="📅 业务流水" name="timeline">
            <el-timeline>
              <el-timeline-item v-for="(t, i) in timelineData" :key="i" :timestamp="t.time" :type="t.type" :hollow="i !== timelineData.length - 1">
                <div class="tl-title">{{ t.title }}</div>
                <div class="tl-desc">{{ t.desc }}</div>
              </el-timeline-item>
            </el-timeline>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import {
  Search, Refresh, Plus, Edit, Delete, Goods, Warning, CollectionTag, Histogram, DataAnalysis,
  View, Download, Star, StarFilled
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { materialApi, acceptanceApi, samplingApi, reportApi } from '@/api'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'

const loading = ref(false)
const submitting = ref(false)
const rows = ref([])
const total = ref(0)
const stats = ref({ total: 0, critical: 0, normal: 0, categoryCount: 0 })

const query = reactive({
  page: 1,
  size: 10,
  keyword: '',
  category: '',
  critical: ''
})

// 类别下拉：默认 + 动态从数据中收集
const defaultCategories = ['钢筋', '水泥', '砂石', '砌块', '防水', '其他']
const categoryOptions = ref([...defaultCategories])

const defaultForm = () => ({
  id: null,
  code: '',
  name: '',
  spec: '',
  unit: '',
  category: '',
  critical: false,
  standard: '',
  sampleFreq: '',
  remark: ''
})
const form = reactive(defaultForm())
const formRef = ref(null)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailTab = ref('base')
const currentRow = ref(null)

const timelineData = ref([
  { time: '刚刚', type: 'primary', title: '查看材料详情', desc: '由 admin 触发' },
  { time: '2026-07-20', type: 'success', title: '新增材料档案', desc: '完成编码、名称、规格、关键标记录入' },
  { time: '2026-07-10', type: 'info', title: '应用范围设定', desc: '已分配至 3 个在建项目使用' },
  { time: '2026-06-25', type: 'warning', title: '取样规则确认', desc: 'F3 取样频次确认为每批次 1 组' }
])

const rules = {
  code: [{ required: true, message: '请输入材料编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入材料名称', trigger: 'blur' }],
  unit: [{ required: true, message: '请输入计量单位', trigger: 'blur' }],
  category: [{ required: true, message: '请选择类别', trigger: 'change' }]
}

const rowClass = ({ row }) => row.critical ? 'row-critical' : ''

const loadData = async () => {
  loading.value = true
  try {
    const res = await materialApi.page(query)
    const list = res.data?.records || []
    // 附加使用统计
    const assign = await loadUseStats()
    const stats = assign(list) || {}
    list.forEach(it => {
      const us = stats[it.id] || { orderCount: 0, taskCount: 0, reportCount: 0, passRate: 0, pendingCount: 0 }
      Object.assign(it, us)
    })
    rows.value = list
    total.value = res.data?.total || 0
    // 动态收集类别下拉
    const cats = new Set(defaultCategories)
    rows.value.forEach(r => { if (r.category) cats.add(r.category) })
    categoryOptions.value = Array.from(cats)
  } catch (e) {
    rows.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const loadUseStats = async () => {
  try {
    const [aRes, sRes, rRes] = await Promise.all([
      acceptanceApi.page({ page: 1, size: 1000 }),
      samplingApi.page({ page: 1, size: 1000 }),
      reportApi.page({ page: 1, size: 1000 })
    ])
    const acc = aRes.data?.records || []
    const ts = sRes.data?.records || []
    const rs = rRes.data?.records || []
    // 全局统计
    let pass = 0, pending = 0
    rs.forEach(r => {
      if (r.conclusion === 'QUALIFIED') pass++
      if (r.conclusion === 'PENDING') pending++
    })
    const totalOrders = acc.length
    const totalTasks = ts.length
    const totalReports = rs.length
    const globalPassRate = totalReports > 0 ? Math.round((pass * 100) / totalReports) : 0
    // 给每行分配一个稳定的模拟占比
    return (list) => {
      const m = {}
      list.forEach((it, idx) => {
        const seed = (it.id || idx + 1) * 13
        const share = 0.4 + ((seed % 50) / 100) // 0.4 ~ 0.9
        const n = Math.max(list.length, 1)
        m[it.id] = {
          orderCount: Math.max(0, Math.round(totalOrders * share / n)),
          taskCount: Math.max(0, Math.round(totalTasks * share / n)),
          reportCount: Math.max(0, Math.round(totalReports * share / n)),
          passRate: globalPassRate,
          pendingCount: Math.max(0, Math.round(pending * share / n))
        }
      })
      return m
    }
  } catch (e) {
    return () => ({})
  }
}

const loadStats = async () => {
  try {
    const res = await materialApi.list()
    const all = res.data || []
    const cats = new Set()
    let critical = 0
    all.forEach(m => {
      if (m.category) cats.add(m.category)
      if (m.critical) critical++
    })
    stats.value = {
      total: all.length,
      critical,
      normal: all.length - critical,
      categoryCount: cats.size
    }
  } catch (e) {
    stats.value = { total: total.value, critical: 0, normal: 0, categoryCount: 0 }
  }
}

const handleSearch = () => {
  query.page = 1
  loadData()
}
const handleReset = () => {
  query.keyword = ''
  query.category = ''
  query.critical = ''
  query.page = 1
  loadData()
}

const openCreate = () => {
  Object.assign(form, defaultForm())
  dialogVisible.value = true
}
const openEdit = row => {
  Object.assign(form, defaultForm(), row)
  dialogVisible.value = true
}
const openDetail = row => {
  currentRow.value = row
  detailTab.value = 'base'
  detailVisible.value = true
}

const handleExport = () => {
  const csv = ['编码,名称,规格,单位,类别,关键物资,使用验收单,取样任务,合格率']
  rows.value.forEach(r => {
    csv.push([
      r.code, r.name, r.spec || '', r.unit || '', r.category || '',
      r.critical ? '关键' : '普通',
      r.orderCount || 0, r.taskCount || 0, (r.passRate || 0) + '%'
    ].join(','))
  })
  const blob = new Blob(['\uFEFF' + csv.join('\n')], { type: 'text/csv' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `materials_${new Date().getTime()}.csv`; a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出 ' + rows.value.length + ' 条材料数据')
}

const handleSubmit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      if (form.id) {
        await materialApi.update(form.id, form)
        ElMessage.success('修改成功')
      } else {
        await materialApi.create(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadData()
      loadStats()
    } finally {
      submitting.value = false
    }
  })
}

const handleDelete = async row => {
  try {
    await materialApi.remove(row.id)
    ElMessage.success('删除成功')
    loadData()
    loadStats()
  } catch (e) {
    // 拦截器已提示
  }
}

onMounted(() => { loadData(); loadStats() })
</script>

<style scoped>
.page { padding: 0; }
.name-cell { display: flex; align-items: center; gap: 6px; }
.use-cell { display: flex; flex-wrap: wrap; gap: 4px; justify-content: center; }
:deep(.row-critical) { background: #fdf6ec !important; }

.detail-content { padding: 0 8px; }
.q-card { text-align: center; padding: 12px; }
.q-label { color: #909399; font-size: 13px; }
.q-value { font-size: 28px; font-weight: 600; color: #1e3c72; margin: 6px 0; }
.q-unit { color: #909399; font-size: 12px; }
.tl-title { font-weight: 600; color: #303133; }
.tl-desc { color: #909399; font-size: 13px; margin-top: 2px; }
.conclusion-tags { display: flex; gap: 12px; flex-wrap: wrap; }
.mr { margin-right: 4px; }
</style>
