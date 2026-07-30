<template>
  <div class="page">
    <!-- 项目全程流程 -->
    <ProjectFlowGuide current="F6" />

    <!-- 顶部状态统计 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#f56c6c"><Warning /></el-icon>
          <div class="sm-label">待发起</div>
          <div class="sm-value" style="color:#f56c6c">{{ statusCount.PENDING_RECHECK }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#e6a23c"><Lock /></el-icon>
          <div class="sm-label">已加倍取样</div>
          <div class="sm-value" style="color:#e6a23c">{{ statusCount.DOUBLE_SAMPLED }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#409eff"><Promotion /></el-icon>
          <div class="sm-label">已送复检</div>
          <div class="sm-value" style="color:#409eff">{{ statusCount.SENT_RECHECK }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#67c23a"><CircleCheck /></el-icon>
          <div class="sm-label">复检合格率</div>
          <div class="sm-value" style="color:#67c23a">{{ rechPassRate }}%</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <div class="toolbar">
        <el-form :inline="true" :model="query" @submit.prevent>
          <el-form-item label="关键字">
            <el-input v-model="query.keyword" placeholder="复检单号/原报告号/材料" clearable style="width: 220px" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="工程项目">
            <el-select v-model="query.projectId" placeholder="全部" clearable style="width: 180px">
              <el-option v-for="p in projects" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="query.status" placeholder="全部" clearable style="width: 160px">
              <el-option label="待发起" value="PENDING_RECHECK" />
              <el-option label="已加倍取样" value="DOUBLE_SAMPLED" />
              <el-option label="已送复检" value="SENT_RECHECK" />
              <el-option label="复检合格" value="CLOSED_PASSED" />
              <el-option label="复检不合格" value="CLOSED_REJECTED" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="toolbar-right">
          <el-button :icon="Download" @click="handleExport">导出CSV</el-button>
          <el-button type="danger" :icon="Warning" @click="openCreateFromUnqualified">从不合格报告发起</el-button>
        </div>
      </div>

      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px">
        <template #title>
          演示流程：在 F4 登记一份"不合格"报告 → 在此点击"从不合格报告发起"选择该报告 → 加倍取样 → 送复检 → 录入复检结果（合格关闭 / 不合格退场）
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="rows" border stripe empty-text="暂无复检工单，需先在 F4 登记不合格报告" :row-class-name="rowClass" @row-click="openDetail">
        <el-table-column type="index" label="#" width="55" align="center" />
        <el-table-column prop="recheckNo" label="复检单号" width="180">
          <template #default="{ row }">
            <el-link type="primary" underline="never" @click.stop="openDetail(row)">{{ row.recheckNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="originalReportNo" label="原报告" width="180" />
        <el-table-column prop="projectName" label="工程项目" min-width="180" show-overflow-tooltip />
        <el-table-column prop="materialName" label="材料" min-width="120" />
        <el-table-column prop="specification" label="规格" width="120" />
        <el-table-column prop="batchNo" label="批号" width="140" />
        <el-table-column prop="sealNo" label="封样编号" width="160" />
        <el-table-column prop="recheckLabName" label="复检机构" min-width="160" show-overflow-tooltip />
        <el-table-column label="状态" width="130" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click.stop="openDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING_RECHECK'" link type="success" :icon="Lock" @click.stop="openSeal(row)">加倍封样</el-button>
            <el-button v-if="row.status === 'DOUBLE_SAMPLED'" link type="warning" :icon="Promotion" @click.stop="openSend(row)">送复检</el-button>
            <el-button v-if="row.status === 'SENT_RECHECK'" link type="success" :icon="Check" @click.stop="openComplete(row, true)">合格关闭</el-button>
            <el-button v-if="row.status === 'SENT_RECHECK'" link type="danger" :icon="Close" @click.stop="openComplete(row, false)">不合格退场</el-button>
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

    <!-- 从不合格报告发起 -->
    <el-dialog v-model="createVisible" title="从不合格报告发起复检" width="720px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="原报告" prop="originalReportId">
          <el-select v-model="form.originalReportId" placeholder="选择不合格报告" filterable style="width:100%">
            <el-option v-for="r in unqReports" :key="r.id" :label="`${r.reportNo} - ${r.materialName} - ${r.projectName || ''}`" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="代表数量" prop="representativeQuantity"><el-input-number v-model="form.representativeQuantity" :min="0" :precision="2" :step="1" style="width:100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="加倍取样" prop="doubleSampleQuantity"><el-input v-model="form.doubleSampleQuantity" placeholder="如：2组 / 6根" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="见证人"><el-input v-model="form.witnessName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="见证单位"><el-input v-model="form.witnessUnit" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="经办人"><el-input v-model="form.handlerName" /></el-form-item>
        <el-form-item label="复检原因">
          <el-input v-model="form.reason" type="textarea" :rows="2" placeholder="如：原报告检测结果不符合规范要求" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitting" @click="handleCreate">发起复检</el-button>
      </template>
    </el-dialog>

    <!-- 加倍封样 -->
    <el-dialog v-model="sealVisible" title="加倍取样封样登记" width="560px">
      <el-form :model="sealForm" label-width="100px">
        <el-form-item label="复检封样号" required>
          <el-input v-model="sealForm.sealNo" placeholder="RE-SEAL-2026-0001" />
        </el-form-item>
        <el-form-item label="取样日期">
          <el-date-picker v-model="sealForm.samplingDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="取样人">
          <el-input v-model="sealForm.samplerName" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sealVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSeal">确认</el-button>
      </template>
    </el-dialog>

    <!-- 送检 -->
    <el-dialog v-model="sendVisible" title="送复检登记" width="560px">
      <el-form :model="sendForm" label-width="100px">
        <el-form-item label="复检机构" required>
          <el-select v-model="sendForm.recheckLabId" placeholder="请选择" filterable style="width:100%">
            <el-option v-for="l in labs" :key="l.id" :label="l.name" :value="l.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="送检方式">
          <el-radio-group v-model="sendForm.sendType">
            <el-radio value="现场送检">现场送检</el-radio>
            <el-radio value="快递寄送">快递寄送</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="送检备注">
          <el-input v-model="sendForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sendVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSend">确认</el-button>
      </template>
    </el-dialog>

    <!-- 关闭 -->
    <el-dialog v-model="completeVisible" :title="completeForm.pass ? '复检合格关闭' : '复检不合格退场'" width="560px">
      <el-form :model="completeForm" label-width="100px">
        <el-form-item label="复检报告号" required>
          <el-input v-model="completeForm.recheckReportNo" />
        </el-form-item>
        <el-form-item label="复检结果">
          <el-input v-model="completeForm.recheckResult" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="处置意见">
          <el-input v-model="completeForm.disposalOpinion" type="textarea" :rows="3" :placeholder="completeForm.pass ? '如：准予使用' : '如：全批次退货退场'" />
        </el-form-item>
        <el-form-item v-if="!completeForm.pass" label="退场方式">
          <el-radio-group v-model="completeForm.disposalType">
            <el-radio value="退货">退货</el-radio>
            <el-radio value="降级使用">降级使用</el-radio>
            <el-radio value="销毁">销毁</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeVisible = false">取消</el-button>
        <el-button :type="completeForm.pass ? 'success' : 'danger'" :loading="submitting" @click="handleComplete">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情 -->
    <el-drawer v-model="detailVisible" :title="`复检单详情 · ${detail?.recheckNo || ''}`" size="78%">
      <template v-if="detail">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="复检单号">{{ detail.recheckNo }}</el-descriptions-item>
          <el-descriptions-item label="原报告">{{ detail.originalReportNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(detail.status)" size="small">{{ statusLabel(detail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="工程项目" :span="2">{{ detail.projectName }}</el-descriptions-item>
          <el-descriptions-item label="供应商">{{ detail.supplierName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="材料">{{ detail.materialName }}</el-descriptions-item>
          <el-descriptions-item label="规格">{{ detail.specification || '-' }}</el-descriptions-item>
          <el-descriptions-item label="批号">{{ detail.batchNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="代表数量">{{ detail.representativeQuantity || '-' }} 吨</el-descriptions-item>
          <el-descriptions-item label="加倍取样量">{{ detail.doubleSampleQuantity || '-' }}</el-descriptions-item>
          <el-descriptions-item label="封样编号">{{ detail.sealNo || '尚未封样' }}</el-descriptions-item>
          <el-descriptions-item label="复检机构">{{ detail.recheckLabName || '尚未指定' }}</el-descriptions-item>
          <el-descriptions-item label="复检报告号">{{ detail.recheckReportNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="见证人">{{ detail.witnessName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="取样日期">{{ detail.samplingDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="经办人">{{ detail.handlerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="复检原因" :span="3">{{ detail.reason || '-' }}</el-descriptions-item>
          <el-descriptions-item label="复检结果" :span="3">{{ detail.recheckResult || '-' }}</el-descriptions-item>
          <el-descriptions-item label="处置意见" :span="3">{{ detail.disposalOpinion || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="3">{{ detail.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-tabs v-model="detailTab" class="detail-tabs" style="margin-top: 14px">
          <el-tab-pane label="📅 复检全流程时间轴" name="timeline">
            <el-timeline>
              <el-timeline-item v-for="(t, i) in timelineData" :key="i" :timestamp="t.time" :type="t.type" :hollow="i !== timelineData.length - 1" placement="top">
                <div class="tl-title">{{ t.title }}</div>
                <div class="tl-desc">{{ t.desc }}</div>
              </el-timeline-item>
            </el-timeline>
          </el-tab-pane>

          <el-tab-pane label="⚠️ 原报告信息" name="original">
            <el-table v-if="originalReport" :data="[originalReport]" border size="small">
              <el-table-column prop="reportNo" label="报告编号" width="180" />
              <el-table-column prop="materialName" label="材料" min-width="160" />
              <el-table-column prop="labName" label="检测机构" min-width="160" show-overflow-tooltip />
              <el-table-column prop="reportDate" label="报告日期" width="120" align="center" />
              <el-table-column prop="testerName" label="检验员" width="100" align="center" />
              <el-table-column label="结论" width="100" align="center">
                <template #default="{ row }">
                  <el-tag type="danger" size="small">不合格</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
            </el-table>
            <el-empty v-else description="原报告信息加载失败" :image-size="60" />
          </el-tab-pane>
        </el-tabs>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import {
  Search, Refresh, Warning, View, Lock, Promotion, Check, Close, CircleCheck, Download
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'
import { recheckApi } from '@/api/recheck'
import { reportApi } from '@/api/report'
import { labApi, projectApi } from '@/api/basicdata'

const loading = ref(false), submitting = ref(false)
const rows = ref([]), total = ref(0)
const projects = ref([]), labs = ref([])
const unqReports = ref([])
const statusCount = ref({ PENDING_RECHECK: 0, DOUBLE_SAMPLED: 0, SENT_RECHECK: 0, CLOSED_PASSED: 0, CLOSED_REJECTED: 0 })

const query = reactive({ page: 1, size: 10, keyword: '', projectId: '', status: '' })

const createVisible = ref(false)
const formRef = ref(null)
const defaultForm = () => ({
  originalReportId: null, representativeQuantity: 0, doubleSampleQuantity: '',
  witnessName: '', witnessUnit: '', handlerName: '', reason: '', remark: ''
})
const form = reactive(defaultForm())
const rules = {
  originalReportId: [{ required: true, message: '请选择原报告', trigger: 'change' }],
  representativeQuantity: [{ required: true, message: '请输入代表数量', trigger: 'blur' }],
  doubleSampleQuantity: [{ required: true, message: '请输入加倍取样量', trigger: 'blur' }]
}

const sealVisible = ref(false)
const sealTarget = ref(null)
const sealForm = reactive({ sealNo: '', samplingDate: '', samplerName: '' })

const sendVisible = ref(false)
const sendTarget = ref(null)
const sendForm = reactive({ recheckLabId: null, sendType: '现场送检', remark: '' })

const completeVisible = ref(false)
const completeTarget = ref(null)
const completeForm = reactive({ pass: true, recheckReportNo: '', recheckResult: '', disposalOpinion: '', disposalType: '退货' })

const detailVisible = ref(false)
const detail = ref(null)
const detailTab = ref('timeline')
const originalReport = ref(null)

const statusType = s => ({
  PENDING_RECHECK: 'danger', DOUBLE_SAMPLED: 'warning', SENT_RECHECK: 'info',
  CLOSED_PASSED: 'success', CLOSED_REJECTED: 'danger'
}[s] || 'info')
const statusLabel = s => ({
  PENDING_RECHECK: '待发起', DOUBLE_SAMPLED: '已加倍取样', SENT_RECHECK: '已送复检',
  CLOSED_PASSED: '复检合格', CLOSED_REJECTED: '复检不合格'
}[s] || s || '-')

const rechPassRate = computed(() => {
  const p = statusCount.value.CLOSED_PASSED || 0
  const t = (statusCount.value.CLOSED_PASSED || 0) + (statusCount.value.CLOSED_REJECTED || 0)
  if (!t) return 0
  return Math.round(p * 1000 / t) / 10
})

function rowClass({ row }) {
  if (row.status === 'CLOSED_REJECTED') return 'row-fail'
  if (row.status === 'CLOSED_PASSED') return 'row-pass'
  if (row.status === 'PENDING_RECHECK') return 'row-pending'
  return ''
}

const timelineData = computed(() => {
  if (!detail.value) return []
  const list = []
  list.push({ time: detail.value.createTime || '-', type: 'danger', title: '⚠️ 复检工单创建', desc: `原报告 ${detail.value.originalReportNo} 检测不合格，由 ${detail.value.handlerName || '经办人'} 发起复检。原因：${detail.value.reason || '-'}` })
  if (detail.value.sealNo) {
    list.push({ time: detail.value.samplingDate || '-', type: 'warning', title: '🔒 已完成加倍取样封样', desc: `复检封样编号：${detail.value.sealNo}，取样人：${detail.value.samplerName || '-'}` })
  } else {
    list.push({ time: '待执行', type: 'warning', title: '⏳ 待加倍取样', desc: '请在列表中点击"加倍封样"完成登记' })
  }
  if (detail.value.recheckLabName) {
    list.push({ time: detail.value.sendTime || '-', type: 'info', title: '🚚 已送复检', desc: `送至 ${detail.value.recheckLabName} 开展复检` })
  } else {
    list.push({ time: '未开始', type: 'info', title: '⏸ 尚未送检', desc: '封样后可指定复检机构' })
  }
  if (detail.value.status === 'CLOSED_PASSED') {
    list.push({ time: detail.value.completeTime || '-', type: 'success', title: '✅ 复检合格关闭', desc: `复检报告号：${detail.value.recheckReportNo || '-'}。处置：${detail.value.disposalOpinion || '准予使用'}` })
  } else if (detail.value.status === 'CLOSED_REJECTED') {
    list.push({ time: detail.value.completeTime || '-', type: 'danger', title: '❌ 复检不合格退场', desc: `复检报告号：${detail.value.recheckReportNo || '-'}。处置：${detail.value.disposalOpinion || '全批次退场'}` })
  } else if (detail.value.status === 'SENT_RECHECK') {
    list.push({ time: '等待', type: 'warning', title: '⏳ 等待复检结果', desc: '复检完成后请录入结果' })
  }
  return list
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await recheckApi.page(query)
    rows.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { rows.value = []; total.value = 0 }
  finally { loading.value = false }
}

const loadStatusCount = async () => {
  try {
    const all = await recheckApi.page({ page: 1, size: 1000 })
    const records = all.data?.records || []
    statusCount.value = {
      PENDING_RECHECK: records.filter(x => x.status === 'PENDING_RECHECK').length,
      DOUBLE_SAMPLED: records.filter(x => x.status === 'DOUBLE_SAMPLED').length,
      SENT_RECHECK: records.filter(x => x.status === 'SENT_RECHECK').length,
      CLOSED_PASSED: records.filter(x => x.status === 'CLOSED_PASSED').length,
      CLOSED_REJECTED: records.filter(x => x.status === 'CLOSED_REJECTED').length
    }
  } catch (e) {}
}

const handleSearch = () => { query.page = 1; loadData() }
const handleReset = () => { Object.assign(query, { page: 1, keyword: '', projectId: '', status: '' }); loadData() }

const handleExport = () => {
  if (!rows.value.length) { ElMessage.warning('暂无数据可导出'); return }
  const headers = ['复检单号', '原报告号', '项目', '材料', '规格', '批号', '封样编号', '复检机构', '状态']
  const lines = [headers.join(',')]
  rows.value.forEach(r => {
    lines.push([
      r.recheckNo, r.originalReportNo, `"${(r.projectName || '').replace(/"/g, '""')}"`,
      r.materialName, r.specification || '', r.batchNo || '',
      r.sealNo || '', `"${(r.recheckLabName || '').replace(/"/g, '""')}"`,
      statusLabel(r.status)
    ].join(','))
  })
  const csv = '\uFEFF' + lines.join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `复检工单_${new Date().toISOString().slice(0, 10)}.csv`
  a.click(); URL.revokeObjectURL(url)
  ElMessage.success('已导出 CSV')
}

const openCreateFromUnqualified = async () => {
  try {
    const res = await reportApi.page({ page: 1, size: 200, conclusion: 'UNQUALIFIED' })
    unqReports.value = res.data?.records || []
  } catch (e) { unqReports.value = [] }
  Object.assign(form, defaultForm())
  createVisible.value = true
}

const handleCreate = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      await recheckApi.create(form)
      ElMessage.success('已发起复检')
      createVisible.value = false
      loadData()
      loadStatusCount()
    } finally { submitting.value = false }
  })
}

const openSeal = row => {
  sealTarget.value = row
  Object.assign(sealForm, { sealNo: '', samplingDate: new Date().toISOString().slice(0, 10), samplerName: '' })
  sealVisible.value = true
}
const handleSeal = async () => {
  if (!sealForm.sealNo) { ElMessage.error('请输入封样编号'); return }
  submitting.value = true
  try { await recheckApi.seal(sealTarget.value.id, sealForm); ElMessage.success('已封样'); sealVisible.value = false; loadData(); loadStatusCount() }
  finally { submitting.value = false }
}

const openSend = row => {
  sendTarget.value = row
  Object.assign(sendForm, { recheckLabId: null, sendType: '现场送检', remark: '' })
  sendVisible.value = true
}
const handleSend = async () => {
  if (!sendForm.recheckLabId) { ElMessage.error('请选择复检机构'); return }
  submitting.value = true
  try { await recheckApi.send(sendTarget.value.id, sendForm); ElMessage.success('已送复检'); sendVisible.value = false; loadData(); loadStatusCount() }
  finally { submitting.value = false }
}

const openComplete = (row, pass) => {
  completeTarget.value = row
  Object.assign(completeForm, { pass, recheckReportNo: '', recheckResult: '', disposalOpinion: '', disposalType: '退货' })
  completeVisible.value = true
}
const handleComplete = async () => {
  if (!completeForm.recheckReportNo) { ElMessage.error('请输入复检报告号'); return }
  submitting.value = true
  try { await recheckApi.complete(completeTarget.value.id, completeForm); ElMessage.success('已关闭'); completeVisible.value = false; loadData(); loadStatusCount() }
  finally { submitting.value = false }
}

const openDetail = async row => {
  try {
    const r = await recheckApi.get(row.id)
    detail.value = r.data
    detailTab.value = 'timeline'
    detailVisible.value = true
    // 加载原报告
    if (r.data?.originalReportId) {
      try {
        const rr = await reportApi.get(r.data.originalReportId)
        originalReport.value = rr.data
      } catch (e) { originalReport.value = null }
    } else {
      originalReport.value = null
    }
  } catch (e) {}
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
:deep(.row-pending) td { background: #fdf6ec !important; }
</style>
