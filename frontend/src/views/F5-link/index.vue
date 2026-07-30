<template>
  <div class="page">
    <!-- 项目全程流程 -->
    <ProjectFlowGuide current="F5" />

    <!-- 顶部状态统计 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#409eff"><Connection /></el-icon>
          <div class="sm-label">主报告关联</div>
          <div class="sm-value" style="color:#409eff">{{ typeCount.PRIMARY }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#909399"><Files /></el-icon>
          <div class="sm-label">补充报告</div>
          <div class="sm-value" style="color:#909399">{{ typeCount.SUPPLEMENTARY }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#e6a23c"><Warning /></el-icon>
          <div class="sm-label">复检报告</div>
          <div class="sm-value" style="color:#e6a23c">{{ typeCount.RECHECK }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#1e3c72"><Histogram /></el-icon>
          <div class="sm-label">累计关联</div>
          <div class="sm-value" style="color:#1e3c72">{{ total }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <div class="toolbar">
        <el-form :inline="true" :model="query" @submit.prevent>
          <el-form-item label="关键字">
            <el-input v-model="query.keyword" placeholder="报告编号/任务单号/验收单号" clearable style="width: 240px" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="工程项目">
            <el-select v-model="query.projectId" placeholder="全部" clearable style="width: 180px">
              <el-option v-for="p in projects" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="关联类型">
            <el-select v-model="query.linkType" placeholder="全部" clearable style="width: 150px">
              <el-option label="主检测报告" value="PRIMARY" />
              <el-option label="补充报告" value="SUPPLEMENTARY" />
              <el-option label="复检报告" value="RECHECK" />
              <el-option label="抽检关联" value="SAMPLING_BIND" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="toolbar-right">
          <el-button :icon="Download" @click="handleExport">导出CSV</el-button>
          <el-button type="primary" :icon="Plus" @click="openCreate">新建关联</el-button>
        </div>
      </div>

      <el-alert v-if="fromReport" type="success" :closable="false" show-icon style="margin-bottom: 12px">
        <template #title>
          来自 F4 报告页跳转：将报告 {{ fromReportNo }} 与验收单/取样任务建立多维关联
        </template>
      </el-alert>
      <el-alert v-else type="info" :closable="false" show-icon style="margin-bottom: 12px">
        <template #title>
          说明：本模块将报告与验收单、取样任务多维关联。可在 F4 报告管理中点击"关联"按钮快速选择。
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="rows" border stripe empty-text="暂无关联记录" @row-click="openDetail">
        <el-table-column type="index" label="#" width="55" align="center" />
        <el-table-column label="关联类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="linkTypeColor(row.linkType)" size="small">{{ linkTypeLabel(row.linkType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reportNo" label="报告编号" width="180">
          <template #default="{ row }">
            <el-link type="primary" underline="never" @click.stop="openDetail(row)">{{ row.reportNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="acceptanceOrderNo" label="关联验收单" width="180" />
        <el-table-column prop="samplingTaskNo" label="关联任务单" width="180" />
        <el-table-column prop="projectName" label="工程项目" min-width="200" show-overflow-tooltip />
        <el-table-column prop="materialName" label="材料" min-width="120" />
        <el-table-column prop="operatorName" label="操作人" width="100" align="center" />
        <el-table-column prop="createTime" label="建立时间" width="170" align="center" />
        <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click.stop="openDetail(row)">详情</el-button>
            <el-popconfirm title="确认解除该关联？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button link type="danger" :icon="Delete" @click.stop>解除</el-button>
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
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 新建关联 -->
    <el-dialog v-model="createVisible" title="建立报告多维关联" width="820px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="报告" prop="reportId">
          <el-select v-model="form.reportId" placeholder="选择检测报告" filterable style="width:100%">
            <el-option v-for="r in reports" :key="r.id" :label="`${r.reportNo} - ${r.materialName} - ${r.projectName || ''}`" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="验收单">
              <el-select v-model="form.acceptanceOrderId" placeholder="可选" filterable clearable style="width:100%">
                <el-option v-for="a in acceptances" :key="a.id" :label="`${a.orderNo} - ${a.projectName}`" :value="a.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="取样任务">
              <el-select v-model="form.samplingTaskId" placeholder="可选" filterable clearable style="width:100%">
                <el-option v-for="s in samplings" :key="s.id" :label="`${s.taskNo} - ${s.materialName}`" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="关联类型" prop="linkType">
              <el-select v-model="form.linkType" placeholder="请选择" style="width:100%">
                <el-option label="主检测报告" value="PRIMARY" />
                <el-option label="补充报告" value="SUPPLEMENTARY" />
                <el-option label="复检报告" value="RECHECK" />
                <el-option label="抽检关联" value="SAMPLING_BIND" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联强度">
              <el-rate v-model="form.strength" :max="5" show-text />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="关联说明">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="如：同批材料同次进场；同型号补充送检等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="`关联详情 · ${detail?.reportNo || ''}`" size="60%">
      <template v-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="报告编号">{{ detail.reportNo }}</el-descriptions-item>
          <el-descriptions-item label="关联类型">
            <el-tag :type="linkTypeColor(detail.linkType)" size="small">{{ linkTypeLabel(detail.linkType) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="关联验收单">{{ detail.acceptanceOrderNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="关联任务单">{{ detail.samplingTaskNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="工程项目" :span="2">{{ detail.projectName }}</el-descriptions-item>
          <el-descriptions-item label="材料">{{ detail.materialName }}</el-descriptions-item>
          <el-descriptions-item label="操作人">{{ detail.operatorName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="建立时间" :span="2">{{ detail.createTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="关联说明" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">🔗 关联链路图谱</el-divider>
        <div class="link-graph">
          <div class="node node-report">
            <div class="node-icon">📄</div>
            <div class="node-title">报告</div>
            <div class="node-text">{{ detail.reportNo }}</div>
          </div>
          <div class="edge">
            <el-icon><Right /></el-icon>
            <span class="edge-text">{{ linkTypeLabel(detail.linkType) }}</span>
          </div>
          <div v-if="detail.acceptanceOrderNo" class="node node-acceptance">
            <div class="node-icon">📋</div>
            <div class="node-title">验收单</div>
            <div class="node-text">{{ detail.acceptanceOrderNo }}</div>
          </div>
          <div v-if="detail.samplingTaskNo" class="node node-task">
            <div class="node-icon">🔬</div>
            <div class="node-title">取样任务</div>
            <div class="node-text">{{ detail.samplingTaskNo }}</div>
          </div>
        </div>
        <el-alert type="info" :closable="false" show-icon style="margin-top: 12px">
          <template #title>全生命周期一码追溯说明</template>
          通过本关联关系，可在 F7 一码追溯中按报告编号/任务单号/封样编号反查到对应的验收单与项目档案。
        </el-alert>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import {
  Search, Refresh, Plus, Delete, View, Connection, Files, Warning, Histogram, Download, Right
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'
import { linkApi } from '@/api/link'
import { reportApi } from '@/api/report'
import { acceptanceApi } from '@/api/acceptance'
import { samplingApi } from '@/api/sampling'
import { projectApi } from '@/api/basicdata'

const route = useRoute()
const loading = ref(false), submitting = ref(false)
const rows = ref([]), total = ref(0)
const projects = ref([]), reports = ref([]), acceptances = ref([]), samplings = ref([])
const typeCount = ref({ PRIMARY: 0, SUPPLEMENTARY: 0, RECHECK: 0 })

const fromReport = computed(() => !!route.query.reportId)
const fromReportNo = computed(() => route.query.reportNo || '')

const query = reactive({ page: 1, size: 10, keyword: '', projectId: '', linkType: '' })

const createVisible = ref(false)
const formRef = ref(null)
const defaultForm = () => ({ reportId: null, acceptanceOrderId: null, samplingTaskId: null, linkType: 'PRIMARY', remark: '', strength: 3 })
const form = reactive(defaultForm())
const rules = {
  reportId: [{ required: true, message: '请选择报告', trigger: 'change' }],
  linkType: [{ required: true, message: '请选择关联类型', trigger: 'change' }]
}

const detailVisible = ref(false)
const detail = ref(null)

const linkTypeLabel = t => ({ PRIMARY: '主报告', SUPPLEMENTARY: '补充', RECHECK: '复检', SAMPLING_BIND: '抽检关联' }[t] || t || '-')
const linkTypeColor = t => ({ PRIMARY: 'primary', SUPPLEMENTARY: 'info', RECHECK: 'warning', SAMPLING_BIND: 'success' }[t] || '')

const loadData = async () => {
  loading.value = true
  try {
    const res = await linkApi.page(query)
    rows.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { rows.value = []; total.value = 0 }
  finally { loading.value = false }
}

const loadTypeCount = async () => {
  try {
    const all = await linkApi.page({ page: 1, size: 1000 })
    const records = all.data?.records || []
    typeCount.value = {
      PRIMARY: records.filter(x => x.linkType === 'PRIMARY').length,
      SUPPLEMENTARY: records.filter(x => x.linkType === 'SUPPLEMENTARY').length,
      RECHECK: records.filter(x => x.linkType === 'RECHECK').length
    }
  } catch (e) {}
}

const handleSearch = () => { query.page = 1; loadData() }
const handleReset = () => { Object.assign(query, { page: 1, keyword: '', projectId: '', linkType: '' }); loadData() }

const handleExport = () => {
  if (!rows.value.length) { ElMessage.warning('暂无数据可导出'); return }
  const headers = ['关联类型', '报告编号', '验收单号', '任务单号', '项目', '材料', '操作人', '备注']
  const lines = [headers.join(',')]
  rows.value.forEach(r => {
    lines.push([
      linkTypeLabel(r.linkType), r.reportNo, r.acceptanceOrderNo || '',
      r.samplingTaskNo || '', `"${(r.projectName || '').replace(/"/g, '""')}"`,
      r.materialName, r.operatorName, `"${(r.remark || '').replace(/"/g, '""')}"`
    ].join(','))
  })
  const csv = '\uFEFF' + lines.join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `报告关联_${new Date().toISOString().slice(0, 10)}.csv`
  a.click(); URL.revokeObjectURL(url)
  ElMessage.success('已导出 CSV')
}

const openCreate = async () => {
  try {
    const [r, a, s] = await Promise.all([
      reportApi.page({ page: 1, size: 200 }),
      acceptanceApi.page({ page: 1, size: 200 }),
      samplingApi.page({ page: 1, size: 200 })
    ])
    reports.value = r.data?.records || []
    acceptances.value = a.data?.records || []
    samplings.value = s.data?.records || []
  } catch (e) { reports.value = []; acceptances.value = []; samplings.value = [] }
  Object.assign(form, defaultForm())
  if (fromReport.value && route.query.reportId) form.reportId = Number(route.query.reportId)
  createVisible.value = true
}

const handleSubmit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      await linkApi.create(form)
      ElMessage.success('关联已建立')
      createVisible.value = false
      loadData()
      loadTypeCount()
    } finally { submitting.value = false }
  })
}

const handleDelete = async row => {
  try { await linkApi.remove(row.id); ElMessage.success('已解除'); loadData(); loadTypeCount() } catch (e) {}
}

const openDetail = row => {
  detail.value = row
  detailVisible.value = true
}

const loadDicts = async () => {
  try { const r = await projectApi.list(); projects.value = r.data || [] } catch (e) {}
}

onMounted(() => { loadDicts(); loadData(); loadTypeCount() })
</script>

<style scoped>
.stat-row { margin-bottom: 12px; }
.stat-mini { border-radius: 6px; text-align: center; }
.sm-label { color: #909399; font-size: 13px; }
.sm-value { font-size: 22px; font-weight: bold; margin-top: 4px; }
.toolbar { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; flex-wrap: wrap; gap: 12px; }
.toolbar-right { display: flex; gap: 8px; }
.pager { margin-top: 16px; display: flex; justify-content: flex-end; }

.link-graph { display: flex; align-items: center; gap: 16px; padding: 16px; background: #f8fafc; border-radius: 8px; flex-wrap: wrap; }
.node { background: #fff; border: 1px solid #dcdfe6; border-radius: 8px; padding: 12px 16px; min-width: 140px; text-align: center; box-shadow: 0 2px 6px rgba(0,0,0,0.04); }
.node-report { border-color: #409eff; }
.node-acceptance { border-color: #67c23a; }
.node-task { border-color: #e6a23c; }
.node-icon { font-size: 28px; }
.node-title { font-size: 12px; color: #909399; }
.node-text { font-weight: bold; color: #1e3c72; }
.edge { display: flex; align-items: center; gap: 4px; color: #909399; }
.edge-text { font-size: 12px; }
</style>
