<template>
  <div class="page">
    <!-- 项目全程流程 -->
    <ProjectFlowGuide current="F4" />

    <!-- 顶部状态统计 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#67c23a"><CircleCheck /></el-icon>
          <div class="sm-label">合格报告</div>
          <div class="sm-value" style="color:#67c23a">{{ statusCount.QUALIFIED }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#f56c6c"><CircleClose /></el-icon>
          <div class="sm-label">不合格报告</div>
          <div class="sm-value" style="color:#f56c6c">{{ statusCount.UNQUALIFIED }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#909399"><Clock /></el-icon>
          <div class="sm-label">检测中</div>
          <div class="sm-value" style="color:#909399">{{ statusCount.PENDING }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#1e3c72"><DataLine /></el-icon>
          <div class="sm-label">合格率</div>
          <div class="sm-value" style="color:#1e3c72">{{ qualifiedRate }}%</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <div class="toolbar">
        <el-form :inline="true" :model="query" @submit.prevent>
          <el-form-item label="关键字">
            <el-input v-model="query.keyword" placeholder="报告编号/材料/项目" clearable style="width: 220px" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="工程项目">
            <el-select v-model="query.projectId" placeholder="全部" clearable style="width: 180px">
              <el-option v-for="p in projects" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="检测机构">
            <el-select v-model="query.labId" placeholder="全部" clearable style="width: 180px">
              <el-option v-for="l in labs" :key="l.id" :label="l.name" :value="l.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="结论">
            <el-select v-model="query.conclusion" placeholder="全部" clearable style="width: 120px">
              <el-option label="合格" value="QUALIFIED" />
              <el-option label="不合格" value="UNQUALIFIED" />
              <el-option label="检测中" value="PENDING" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="toolbar-right">
          <el-button :icon="Download" @click="handleExport">导出CSV</el-button>
          <el-button type="primary" :icon="Plus" @click="openRegister">登记报告</el-button>
        </div>
      </div>

      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px">
        <template #title>
          演示流程：完成 F3 取样送检（含实验室接收）→ 在此点击"登记报告"选择该取样任务 → 录入结论/检验员/批准人等 → 完成后可在 F5 报告关联中将其与其它报告/验收单建立多维关联
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="rows" border stripe empty-text="暂无报告，请先在 F3 完成取样送检流程" :row-class-name="rowClass" @row-click="openDetail">
        <el-table-column type="index" label="#" width="55" align="center" />
        <el-table-column prop="reportNo" label="报告编号" width="180">
          <template #default="{ row }">
            <el-link type="primary" underline="never" @click.stop="openDetail(row)">{{ row.reportNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="samplingTaskNo" label="任务单号" width="180" />
        <el-table-column prop="projectName" label="工程项目" min-width="180" show-overflow-tooltip />
        <el-table-column prop="materialName" label="材料" min-width="120" />
        <el-table-column prop="specification" label="规格" width="120" />
        <el-table-column prop="labName" label="检测机构" min-width="160" show-overflow-tooltip />
        <el-table-column prop="reportDate" label="报告日期" width="120" align="center" />
        <el-table-column prop="testerName" label="检验员" width="100" align="center" />
        <el-table-column label="结论" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="conclusionType(row.conclusion)" size="small">{{ conclusionLabel(row.conclusion) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click.stop="openDetail(row)">详情</el-button>
            <el-button link type="warning" :icon="Connection" @click.stop="goLink(row)">关联</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 登记报告 -->
    <el-dialog v-model="registerVisible" title="登记检测报告" width="820px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="取样任务" prop="samplingTaskId">
          <el-select v-model="form.samplingTaskId" placeholder="选择已送检或已接收的任务" filterable style="width:100%" @change="onTaskChange">
            <el-option v-for="s in sentSamplings" :key="s.id" :label="`${s.taskNo} - ${s.materialName} - ${s.projectName || ''}`" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="报告编号" prop="reportNo"><el-input v-model="form.reportNo" placeholder="RPT-20260101-0001" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="报告日期" prop="reportDate"><el-date-picker v-model="form.reportDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="检验员" prop="testerName"><el-input v-model="form.testerName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="批准人" prop="approverName"><el-input v-model="form.approverName" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="检测方法"><el-input v-model="form.testMethod" placeholder="如：GB/T 50082-2009" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="检测依据"><el-input v-model="form.testStandard" placeholder="标准/规范编号" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="检测结论" prop="conclusion">
          <el-radio-group v-model="form.conclusion">
            <el-radio value="QUALIFIED">合格</el-radio>
            <el-radio value="UNQUALIFIED">不合格</el-radio>
            <el-radio value="PENDING">检测中</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="报告附件" prop="fileUrl">
          <el-input v-model="form.fileUrl" placeholder="PDF/图片 URL" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="`报告详情 · ${detail?.reportNo || ''}`" size="78%">
      <template v-if="detail">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="报告编号">{{ detail.reportNo }}</el-descriptions-item>
          <el-descriptions-item label="报告日期">{{ detail.reportDate }}</el-descriptions-item>
          <el-descriptions-item label="结论">
            <el-tag :type="conclusionType(detail.conclusion)" size="small">{{ conclusionLabel(detail.conclusion) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="任务单号">{{ detail.samplingTaskNo }}</el-descriptions-item>
          <el-descriptions-item label="验收单号">{{ detail.acceptanceOrderNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="OCR提取">{{ detail.ocrExtracted ? '是' : '否' }}</el-descriptions-item>
          <el-descriptions-item label="工程项目" :span="2">{{ detail.projectName }}</el-descriptions-item>
          <el-descriptions-item label="供应商">{{ detail.supplierName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="材料">{{ detail.materialName }}</el-descriptions-item>
          <el-descriptions-item label="规格">{{ detail.specification || '-' }}</el-descriptions-item>
          <el-descriptions-item label="批号">{{ detail.batchNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="检测机构">{{ detail.labName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="检验员">{{ detail.testerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="批准人">{{ detail.approverName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="检测方法">{{ detail.testMethod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="检测依据">{{ detail.testStandard || '-' }}</el-descriptions-item>
          <el-descriptions-item label="附件" :span="3">
            <a v-if="detail.fileUrl" :href="detail.fileUrl" target="_blank" rel="noopener">查看附件</a>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="3">{{ detail.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-tabs v-model="detailTab" class="detail-tabs" style="margin-top: 14px">
          <el-tab-pane label="📋 检测项明细" name="items">
            <el-table :data="detail.items || []" border size="small" empty-text="未录入检测项">
              <el-table-column type="index" label="#" width="50" align="center" />
              <el-table-column prop="name" label="检测项" min-width="160" />
              <el-table-column prop="standard" label="标准/限值" width="160" />
              <el-table-column prop="result" label="检测结果" width="120" align="center" />
              <el-table-column label="单项判定" width="100" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.pass === true" type="success" size="small">合格</el-tag>
                  <el-tag v-else-if="row.pass === false" type="danger" size="small">不合格</el-tag>
                  <el-tag v-else type="info" size="small" effect="plain">-</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane :label="`🔗 关联链路 (${relatedLinks.length})`" name="links">
            <el-table v-if="relatedLinks.length" :data="relatedLinks" border size="small">
              <el-table-column label="关联类型" width="120">
                <template #default="{ row }">
                  <el-tag :type="row.linkType === 'PRIMARY' ? 'primary' : (row.linkType === 'RECHECK' ? 'warning' : 'info')" size="small">
                    {{ row.linkType === 'PRIMARY' ? '主报告' : (row.linkType === 'SUPPLEMENTARY' ? '补充' : (row.linkType === 'RECHECK' ? '复检' : '抽检')) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="reportNo" label="报告编号" width="180" />
              <el-table-column prop="acceptanceOrderNo" label="验收单号" width="180" />
              <el-table-column prop="samplingTaskNo" label="任务单号" width="180" />
              <el-table-column prop="operatorName" label="操作人" width="100" align="center" />
              <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
            </el-table>
            <el-empty v-else description="尚无关联关系" :image-size="80" />
          </el-tab-pane>

          <el-tab-pane label="📅 报告时间轴" name="timeline">
            <el-timeline>
              <el-timeline-item v-for="(t, i) in timelineData" :key="i" :timestamp="t.time" :type="t.type" :hollow="i !== timelineData.length - 1" placement="top">
                <div class="tl-title">{{ t.title }}</div>
                <div class="tl-desc">{{ t.desc }}</div>
              </el-timeline-item>
            </el-timeline>
          </el-tab-pane>
        </el-tabs>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Search, Refresh, Plus, View, Connection, CircleCheck, CircleClose, Clock, Download, DataLine
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'
import { reportApi } from '@/api/report'
import { linkApi } from '@/api/link'
import { samplingApi } from '@/api/sampling'
import { projectApi, labApi } from '@/api/basicdata'

const router = useRouter()
const loading = ref(false), submitting = ref(false)
const rows = ref([]), total = ref(0)
const projects = ref([]), labs = ref([])
const sentSamplings = ref([])
const statusCount = ref({ QUALIFIED: 0, UNQUALIFIED: 0, PENDING: 0 })

const query = reactive({ page: 1, size: 10, keyword: '', projectId: '', labId: '', conclusion: '' })

const registerVisible = ref(false)
const formRef = ref(null)
const defaultForm = () => ({
  samplingTaskId: null, reportNo: '', reportDate: '', testerName: '',
  approverName: '', conclusion: 'QUALIFIED', fileUrl: '', remark: '',
  testMethod: '', testStandard: ''
})
const form = reactive(defaultForm())
const rules = {
  samplingTaskId: [{ required: true, message: '请选择取样任务', trigger: 'change' }],
  reportNo: [{ required: true, message: '请输入报告编号', trigger: 'blur' }],
  reportDate: [{ required: true, message: '请选择报告日期', trigger: 'change' }],
  conclusion: [{ required: true, message: '请选择结论', trigger: 'change' }]
}

const detailVisible = ref(false)
const detail = ref(null)
const detailTab = ref('items')
const relatedLinks = ref([])

const conclusionType = c => ({ QUALIFIED: 'success', UNQUALIFIED: 'danger', PENDING: 'info' }[c] || 'info')
const conclusionLabel = c => ({ QUALIFIED: '合格', UNQUALIFIED: '不合格', PENDING: '检测中' }[c] || c || '-')

const qualifiedRate = computed(() => {
  const q = statusCount.value.QUALIFIED || 0
  const total = (statusCount.value.QUALIFIED || 0) + (statusCount.value.UNQUALIFIED || 0)
  if (!total) return 0
  return Math.round(q * 1000 / total) / 10
})

function rowClass({ row }) {
  if (row.conclusion === 'UNQUALIFIED') return 'row-fail'
  if (row.conclusion === 'QUALIFIED') return 'row-pass'
  return ''
}

const timelineData = computed(() => {
  if (!detail.value) return []
  const list = []
  list.push({ time: detail.value.createTime || '-', type: 'primary', title: '📝 检测报告登记', desc: `由 ${detail.value.testerName || '检验员'} 登记，检测机构：${detail.value.labName || '-'}` })
  list.push({ time: detail.value.reportDate || '-', type: 'info', title: '📅 报告出具', desc: `报告日期：${detail.value.reportDate || '-'}` })
  list.push({
    time: '-', type: detail.value.conclusion === 'UNQUALIFIED' ? 'danger' : (detail.value.conclusion === 'QUALIFIED' ? 'success' : 'warning'),
    title: detail.value.conclusion === 'UNQUALIFIED' ? '❌ 检测不合格' : (detail.value.conclusion === 'QUALIFIED' ? '✅ 检测合格' : '⏳ 检测中'),
    desc: detail.value.conclusion === 'UNQUALIFIED' ? '建议在 F6 加倍复检模块发起复检' : (detail.value.conclusion === 'QUALIFIED' ? '准予使用' : '实验室正在开展检测')
  })
  if (relatedLinks.value.length) {
    list.push({ time: '-', type: 'info', title: '🔗 已建立关联', desc: `共 ${relatedLinks.value.length} 条关联关系，可在 F5 报告关联中维护` })
  }
  return list
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await reportApi.page(query)
    rows.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { rows.value = []; total.value = 0 }
  finally { loading.value = false }
}

const loadStatusCount = async () => {
  try {
    const all = await reportApi.page({ page: 1, size: 1000 })
    const records = all.data?.records || []
    statusCount.value = {
      QUALIFIED: records.filter(x => x.conclusion === 'QUALIFIED').length,
      UNQUALIFIED: records.filter(x => x.conclusion === 'UNQUALIFIED').length,
      PENDING: records.filter(x => x.conclusion === 'PENDING').length
    }
  } catch (e) {}
}

const handleSearch = () => { query.page = 1; loadData() }
const handleReset = () => { Object.assign(query, { page: 1, keyword: '', projectId: '', labId: '', conclusion: '' }); loadData() }

const handleExport = () => {
  if (!rows.value.length) { ElMessage.warning('暂无数据可导出'); return }
  const headers = ['报告编号', '任务单号', '项目', '材料', '规格', '检测机构', '检验员', '报告日期', '结论']
  const lines = [headers.join(',')]
  rows.value.forEach(r => {
    lines.push([
      r.reportNo, r.samplingTaskNo, `"${(r.projectName || '').replace(/"/g, '""')}"`,
      r.materialName, r.specification || '', `"${(r.labName || '').replace(/"/g, '""')}"`,
      r.testerName, r.reportDate, conclusionLabel(r.conclusion)
    ].join(','))
  })
  const csv = '\uFEFF' + lines.join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `检测报告_${new Date().toISOString().slice(0, 10)}.csv`
  a.click(); URL.revokeObjectURL(url)
  ElMessage.success('已导出 CSV')
}

const openRegister = async () => {
  try {
    const res = await samplingApi.page({ page: 1, size: 200 })
    sentSamplings.value = (res.data?.records || []).filter(s => ['SENT', 'LAB_RECEIVED'].includes(s.status))
  } catch (e) { sentSamplings.value = [] }
  Object.assign(form, defaultForm(), { reportDate: new Date().toISOString().slice(0, 10) })
  registerVisible.value = true
}

const onTaskChange = id => {
  const t = sentSamplings.value.find(x => x.id === id)
  if (t && !form.reportNo) {
    form.reportNo = `RPT-${(t.taskNo || '').replace(/[^0-9]/g, '').slice(-6) || Date.now().toString().slice(-10)}-001`
  }
}

const handleSubmit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      await reportApi.register(form)
      ElMessage.success('登记成功')
      registerVisible.value = false
      loadData()
      loadStatusCount()
    } finally { submitting.value = false }
  })
}

const openDetail = async row => {
  try {
    const res = await reportApi.get(row.id)
    detail.value = res.data
    detailTab.value = 'items'
    detailVisible.value = true
    loadRelated(res.data)
  } catch (e) {}
}

const loadRelated = async d => {
  relatedLinks.value = []
  try {
    const r = await linkApi.byReport(d.id).catch(() => ({ data: [] }))
    relatedLinks.value = r.data || []
  } catch (e) {}
}

const goLink = row => {
  router.push({ path: '/report-links', query: { reportId: row.id, reportNo: row.reportNo } })
}

const loadDicts = async () => {
  try {
    const [pj, lb] = await Promise.all([projectApi.list(), labApi.list()])
    projects.value = pj.data || []
    labs.value = lb.data || []
  } catch (e) {}
}

onMounted(() => { loadDicts(); loadData(); loadStatusCount() })
</script>

<style scoped>
.stat-row { margin-bottom: 12px; }
.stat-mini { border-radius: 6px; text-align: center; }
.sm-label { color: #909399; font-size: 13px; }
.sm-value { font-size: 22px; font-weight: bold; margin-top: 4px; }
.toolbar { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; flex-wrap: wrap; gap: 12px; }
.toolbar-right { display: flex; gap: 8px; }
.pager { margin-top: 16px; display: flex; justify-content: flex-end; }
.detail-tabs { padding: 0 12px; }
.tl-title { font-weight: bold; color: #1e3c72; }
.tl-desc { color: #606266; font-size: 13px; margin-top: 2px; }
:deep(.row-fail) td { background: #fef0f0 !important; }
:deep(.row-pass) td { background: #f0f9eb !important; }
</style>
