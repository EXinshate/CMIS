<template>
  <div class="page">
    <!-- 项目全程流程引导 · 建筑工程材料进场验收登记与检测报告关联系统 -->
    <ProjectFlowGuide current="F1" />

    <!-- 顶部统计卡 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#1e3c72"><OfficeBuilding /></el-icon>
          <div class="sm-label">项目总数</div>
          <div class="sm-value" style="color:#1e3c72">{{ stats.total || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#409eff"><Loading /></el-icon>
          <div class="sm-label">在建</div>
          <div class="sm-value" style="color:#409eff">{{ stats.building || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#67c23a"><CircleCheck /></el-icon>
          <div class="sm-label">已完工</div>
          <div class="sm-value" style="color:#67c23a">{{ stats.done || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#f56c6c"><CircleClose /></el-icon>
          <div class="sm-label">已停工</div>
          <div class="sm-value" style="color:#f56c6c">{{ stats.stopped || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="page-card">
      <div class="toolbar">
        <el-form :inline="true" :model="query" @submit.prevent>
          <el-form-item label="关键字">
            <el-input v-model="query.keyword" placeholder="项目编号/名称/建设单位" clearable style="width: 220px" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px">
              <el-option label="在建" value="在建" />
              <el-option label="完工" value="完工" />
              <el-option label="停工" value="停工" />
            </el-select>
          </el-form-item>
          <el-form-item label="工程类型">
            <el-select v-model="query.projType" placeholder="全部" clearable style="width: 130px">
              <el-option label="住宅" value="住宅" />
              <el-option label="商业" value="商业" />
              <el-option label="市政" value="市政" />
              <el-option label="工业" value="工业" />
              <el-option label="公建" value="公建" />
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
          <el-button type="success" :icon="Plus" @click="openCreate">新增项目</el-button>
        </div>
      </div>

      <el-alert type="info" :closable="false" show-icon class="demo-alert">
        <template #title>
          <span>项目档案是 F2 进场验收、F3 取样、F4 报告等业务单据的归属依据，请在此维护完整信息（建设/施工/监理/设计单位、项目规模、节点等）。点击行可查看详情与业务统计。</span>
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="rows" border stripe empty-text="暂无项目数据" :row-class-name="rowClass" @row-click="openDetail">
        <el-table-column type="index" label="#" width="55" align="center" />
        <el-table-column prop="code" label="项目编号" width="160">
          <template #default="{ row }">
            <el-link type="primary" underline="never">{{ row.code }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="项目名称" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="name-cell">
              <el-avatar :size="22" class="name-avatar">{{ row.name?.substring(0,1) }}</el-avatar>
              <span>{{ row.name }}</span>
              <el-tag v-if="row.projType" size="small" effect="plain" type="info">{{ row.projType }}</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="owner" label="建设单位" min-width="140" show-overflow-tooltip />
        <el-table-column prop="builder" label="施工单位" min-width="140" show-overflow-tooltip />
        <el-table-column prop="supervisor" label="监理单位" min-width="120" show-overflow-tooltip />
        <el-table-column prop="startDate" label="开工日期" width="110" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small" :effect="row.status === '在建' ? 'dark' : 'plain'">
              {{ row.status || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="业务数据" width="200" align="center">
          <template #default="{ row }">
            <div class="biz-cell">
              <el-tooltip content="验收单数"><el-tag size="small" type="info" effect="plain">📋 {{ row.orderCount || 0 }}</el-tag></el-tooltip>
              <el-tooltip content="取样任务"><el-tag size="small" type="warning" effect="plain">🔬 {{ row.taskCount || 0 }}</el-tag></el-tooltip>
              <el-tooltip content="检测报告"><el-tag size="small" type="success" effect="plain">📄 {{ row.reportCount || 0 }}</el-tag></el-tooltip>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="项目地址" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click.stop="openDetail(row)">详情</el-button>
            <el-button link type="primary" :icon="Edit" @click.stop="openEdit(row)">编辑</el-button>
            <el-popconfirm :title="`确认删除项目 [${row.name}] ？`" @confirm="handleDelete(row)">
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑项目' : '新增项目'" width="760px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="项目编号" prop="code"><el-input v-model="form.code" placeholder="如 PRJ-2026-005" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="项目名称" prop="name"><el-input v-model="form.name" placeholder="如 滨江壹号住宅小区B区" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="工程类型" prop="projType">
            <el-select v-model="form.projType" placeholder="请选择" style="width:100%">
              <el-option label="住宅" value="住宅" />
              <el-option label="商业" value="商业" />
              <el-option label="市政" value="市政" />
              <el-option label="工业" value="工业" />
              <el-option label="公建" value="公建" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="项目规模" prop="scale">
            <el-input v-model="form.scale" placeholder="如 建筑面积 12 万 m²" />
          </el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="建设单位" prop="owner"><el-input v-model="form.owner" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="设计单位" prop="designer"><el-input v-model="form.designer" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="施工单位" prop="builder"><el-input v-model="form.builder" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="监理单位" prop="supervisor"><el-input v-model="form.supervisor" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="开工日期" prop="startDate"><el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="计划竣工" prop="endDate"><el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="项目地址" prop="address"><el-input v-model="form.address" placeholder="如 浙江省杭州市..." /></el-form-item>
        <el-form-item label="项目状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio-button value="在建">在建</el-radio-button>
            <el-radio-button value="完工">完工</el-radio-button>
            <el-radio-button value="停工">停工</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="`项目详情 - ${currentRow?.name || ''}`" size="65%">
      <div v-if="currentRow" class="detail-content">
        <el-tabs v-model="detailTab">
          <el-tab-pane label="📋 基本信息" name="base">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="项目编号">{{ currentRow.code }}</el-descriptions-item>
              <el-descriptions-item label="项目名称">{{ currentRow.name }}</el-descriptions-item>
              <el-descriptions-item label="工程类型">
                <el-tag size="small" type="info">{{ currentRow.projType || '未指定' }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="项目规模">{{ currentRow.scale || '-' }}</el-descriptions-item>
              <el-descriptions-item label="建设单位">{{ currentRow.owner || '-' }}</el-descriptions-item>
              <el-descriptions-item label="设计单位">{{ currentRow.designer || '-' }}</el-descriptions-item>
              <el-descriptions-item label="施工单位">{{ currentRow.builder || '-' }}</el-descriptions-item>
              <el-descriptions-item label="监理单位">{{ currentRow.supervisor || '-' }}</el-descriptions-item>
              <el-descriptions-item label="开工日期">{{ currentRow.startDate || '-' }}</el-descriptions-item>
              <el-descriptions-item label="计划竣工">{{ currentRow.endDate || '-' }}</el-descriptions-item>
              <el-descriptions-item label="项目状态" :span="2">
                <el-tag :type="statusType(currentRow.status)" :effect="currentRow.status === '在建' ? 'dark' : 'plain'">
                  {{ currentRow.status }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="项目地址" :span="2">{{ currentRow.address || '-' }}</el-descriptions-item>
              <el-descriptions-item label="备注" :span="2">{{ currentRow.remark || '-' }}</el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>

          <el-tab-pane label="📊 业务统计" name="biz">
            <el-row :gutter="12">
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">验收单数</div>
                  <div class="q-value" style="color: #409eff">{{ currentRow.orderCount || 0 }}</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">取样任务</div>
                  <div class="q-value" style="color: #e6a23c">{{ currentRow.taskCount || 0 }}</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">检测报告</div>
                  <div class="q-value" style="color: #67c23a">{{ currentRow.reportCount || 0 }}</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">合格率</div>
                  <div class="q-value" style="color: #1e3c72">{{ currentRow.passRate || 0 }}%</div>
                </el-card>
              </el-col>
            </el-row>

            <el-divider content-position="left">参与供应商</el-divider>
            <div v-if="supplierList.length">
              <el-tag v-for="s in supplierList" :key="s" type="success" effect="plain" class="mr">
                {{ s }}
              </el-tag>
            </div>
            <el-empty v-else description="暂无供应商数据" :image-size="60" />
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
  Search, Refresh, Plus, Edit, Delete, OfficeBuilding, Loading,
  CircleCheck, CircleClose, DataAnalysis, View, Download
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { projectApi, acceptanceApi, samplingApi, reportApi } from '@/api'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'

const loading = ref(false), submitting = ref(false)
const rows = ref([]), total = ref(0)
const stats = ref({ total: 0, building: 0, done: 0, stopped: 0 })
const query = reactive({ page: 1, size: 10, keyword: '', status: '', projType: '' })
const defaultForm = () => ({
  id: null, code: '', name: '', owner: '', builder: '', supervisor: '',
  designer: '', address: '', startDate: '', endDate: '', status: '在建',
  projType: '', scale: '', remark: ''
})
const form = reactive(defaultForm())
const formRef = ref(null)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailTab = ref('base')
const currentRow = ref(null)
const supplierList = ref([])

const timelineData = ref([
  { time: '刚刚', type: 'primary', title: '查看项目详情', desc: '由 admin 触发' },
  { time: '2026-07-20', type: 'success', title: '完成月度报告汇总', desc: '本月出具 8 份检测报告，合格率 87%' },
  { time: '2026-06-15', type: 'info', title: '项目节点推进', desc: '主体结构施工至 25 层' },
  { time: '2026-03-01', type: 'warning', title: '项目开工', desc: '项目正式开工' }
])

const rules = {
  code: [{ required: true, message: '请输入项目编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }]
}

const statusType = s => ({ 在建: 'primary', 完工: 'success', 停工: 'danger' }[s] || 'info')
const rowClass = ({ row }) => row.status === '停工' ? 'row-stopped' : ''

const loadData = async () => {
  loading.value = true
  try {
    const res = await projectApi.page(query)
    const list = res.data?.records || []
    const stats = await loadBizStats()
    list.forEach(it => {
      const bs = stats[it.id] || { orderCount: 0, taskCount: 0, reportCount: 0, passRate: 0 }
      Object.assign(it, bs)
    })
    rows.value = list
    total.value = res.data?.total || 0
  } catch (e) { rows.value = []; total.value = 0 }
  finally { loading.value = false }
}

const loadBizStats = async () => {
  try {
    const [aRes, sRes, rRes] = await Promise.all([
      acceptanceApi.page({ page: 1, size: 1000 }),
      samplingApi.page({ page: 1, size: 1000 }),
      reportApi.page({ page: 1, size: 1000 })
    ])
    const map = {}
    const acc = aRes.data?.records || []
    const ts = sRes.data?.records || []
    const rs = rRes.data?.records || []
    acc.forEach(a => {
      if (!a.projectId) return
      if (!map[a.projectId]) map[a.projectId] = { orderCount: 0, taskCount: 0, reportCount: 0, passRate: 0, pass: 0 }
      map[a.projectId].orderCount++
    })
    ts.forEach(t => {
      if (!t.projectId) return
      if (!map[t.projectId]) map[t.projectId] = { orderCount: 0, taskCount: 0, reportCount: 0, passRate: 0, pass: 0 }
      map[t.projectId].taskCount++
    })
    rs.forEach(r => {
      if (!r.projectId) return
      if (!map[r.projectId]) map[r.projectId] = { orderCount: 0, taskCount: 0, reportCount: 0, passRate: 0, pass: 0 }
      map[r.projectId].reportCount++
      if (r.conclusion === 'QUALIFIED') map[r.projectId].pass++
    })
    Object.keys(map).forEach(k => {
      const m = map[k]
      m.passRate = m.reportCount > 0 ? Math.round((m.pass * 100) / m.reportCount) : 0
    })
    return map
  } catch (e) { return {} }
}

const loadStats = async () => {
  try {
    const res = await projectApi.list()
    const all = res.data || []
    stats.value = {
      total: all.length,
      building: all.filter(x => x.status === '在建').length,
      done: all.filter(x => x.status === '完工').length,
      stopped: all.filter(x => x.status === '停工').length
    }
  } catch (e) { stats.value = { total: total.value, building: 0, done: 0, stopped: 0 } }
}

const handleSearch = () => { query.page = 1; loadData() }
const handleReset = () => { query.keyword = ''; query.status = ''; query.projType = ''; query.page = 1; loadData() }
const openCreate = () => { Object.assign(form, defaultForm()); dialogVisible.value = true }
const openEdit = row => { Object.assign(form, defaultForm(), row); dialogVisible.value = true }
const openDetail = async row => {
  currentRow.value = row
  detailTab.value = 'base'
  detailVisible.value = true
  supplierList.value = []
  try {
    const res = await acceptanceApi.page({ page: 1, size: 100, projectId: row.id })
    const set = new Set()
    ;(res.data?.records || []).forEach(o => { if (o.supplierName) set.add(o.supplierName) })
    supplierList.value = Array.from(set)
  } catch (e) { supplierList.value = [] }
}

const handleExport = () => {
  const csv = ['编号,名称,建设单位,施工单位,监理单位,开工日期,状态']
  rows.value.forEach(r => {
    csv.push([r.code, r.name, r.owner || '', r.builder || '', r.supervisor || '', r.startDate || '', r.status || ''].join(','))
  })
  const blob = new Blob(['\uFEFF' + csv.join('\n')], { type: 'text/csv' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `projects_${new Date().getTime()}.csv`; a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出 ' + rows.value.length + ' 条项目数据')
}

const handleSubmit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      if (form.id) { await projectApi.update(form.id, form); ElMessage.success('修改成功') }
      else { await projectApi.create(form); ElMessage.success('新增成功') }
      dialogVisible.value = false
      loadData(); loadStats()
    } finally { submitting.value = false }
  })
}
const handleDelete = async row => { try { await projectApi.remove(row.id); ElMessage.success('删除成功'); loadData(); loadStats() } catch (e) {} }

onMounted(() => { loadData(); loadStats() })
</script>

<style scoped>
.page { padding: 0; }
.flow-step { margin: 16px 0 4px; }
.name-cell { display: flex; align-items: center; gap: 6px; }
.name-avatar { background: linear-gradient(135deg, #1e3c72, #2a5298); color: #fff; font-size: 12px; }
.biz-cell { display: flex; flex-wrap: wrap; gap: 4px; justify-content: center; }
:deep(.row-stopped) { background: #fef0f0 !important; }
.detail-content { padding: 0 8px; }
.q-card { text-align: center; padding: 12px; }
.q-label { color: #909399; font-size: 13px; }
.q-value { font-size: 28px; font-weight: 600; margin: 6px 0; }
.tl-title { font-weight: 600; color: #303133; }
.tl-desc { color: #909399; font-size: 13px; margin-top: 2px; }
.mr { margin-right: 4px; }
</style>
