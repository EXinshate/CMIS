<template>
  <div class="page">
    <!-- 项目全程流程 -->
    <ProjectFlowGuide current="F3" />

    <!-- 顶部状态统计 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#e6a23c"><Clock /></el-icon>
          <div class="sm-label">待取样</div>
          <div class="sm-value" style="color:#e6a23c">{{ statusCount.PENDING_SAMPLE }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#409eff"><Lock /></el-icon>
          <div class="sm-label">已取样</div>
          <div class="sm-value" style="color:#409eff">{{ statusCount.SAMPLED }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#909399"><Promotion /></el-icon>
          <div class="sm-label">已送检</div>
          <div class="sm-value" style="color:#909399">{{ statusCount.SENT }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#67c23a"><CircleCheck /></el-icon>
          <div class="sm-label">已接收</div>
          <div class="sm-value" style="color:#67c23a">{{ statusCount.LAB_RECEIVED }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <div class="toolbar">
        <el-form :inline="true" :model="query" @submit.prevent>
          <el-form-item label="关键字">
            <el-input v-model="query.keyword" placeholder="任务单号/封样号/材料名" clearable style="width: 220px" @keyup.enter="handleSearch" />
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
          <el-form-item label="状态">
            <el-select v-model="query.status" placeholder="全部" clearable style="width: 140px">
              <el-option label="待取样" value="PENDING_SAMPLE" />
              <el-option label="已取样" value="SAMPLED" />
              <el-option label="已送检" value="SENT" />
              <el-option label="已接收" value="LAB_RECEIVED" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="toolbar-right">
          <el-button :icon="Download" @click="handleExport">导出CSV</el-button>
          <el-button type="primary" :icon="MagicStick" @click="openAuto">从验收单生成</el-button>
        </div>
      </div>

      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px">
        <template #title>
          演示流程：完成 F2 验收单（已通过）→ 在此点击"从验收单生成"选择该验收单 → 系统自动生成关键材料取样任务 → 取样封样 → 送检 → 实验室接收 → 在 F4 中登记报告
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="rows" border stripe empty-text="暂无取样任务，请先完成 F2 验收并通过审核" :row-class-name="rowClass" @row-click="openDetail">
        <el-table-column type="index" label="#" width="55" align="center" />
        <el-table-column prop="taskNo" label="任务单号" width="180">
          <template #default="{ row }">
            <el-link type="primary" underline="never" @click.stop="openDetail(row)">{{ row.taskNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="acceptanceOrderNo" label="关联验收单" width="180" />
        <el-table-column prop="projectName" label="工程项目" min-width="180" show-overflow-tooltip />
        <el-table-column prop="materialName" label="材料" min-width="120" />
        <el-table-column prop="specification" label="规格" width="120" />
        <el-table-column prop="batchNo" label="批号" width="140" />
        <el-table-column prop="sealNo" label="封样编号" width="160" />
        <el-table-column prop="labName" label="检测机构" min-width="160" show-overflow-tooltip />
        <el-table-column label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="samplingDate" label="取样日期" width="120" align="center" />
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click.stop="openDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING_SAMPLE'" link type="success" :icon="Lock" @click.stop="openSeal(row)">取样封样</el-button>
            <el-button v-if="row.status === 'SAMPLED'" link type="warning" :icon="Promotion" @click.stop="openSend(row)">送检</el-button>
            <el-button v-if="row.status === 'SENT'" link type="success" :icon="Check" @click.stop="handleReceive(row)">实验室接收</el-button>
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

    <!-- 从验收单生成 -->
    <el-dialog v-model="autoVisible" title="从进场验收单自动生成取样任务" width="640px">
      <el-form label-width="100px">
        <el-form-item label="验收单" required>
          <el-select v-model="autoForm.acceptanceOrderId" placeholder="请选择已通过的验收单" filterable style="width:100%">
            <el-option v-for="a in passedAcceptances" :key="a.id" :label="`${a.orderNo} - ${a.projectName}`" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-alert type="info" :closable="false" show-icon title="系统会为该验收单中关键材料自动生成取样任务" />
      </el-form>
      <template #footer>
        <el-button @click="autoVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleAutoGenerate">生成</el-button>
      </template>
    </el-dialog>

    <!-- 取样封样 -->
    <el-dialog v-model="sealVisible" title="取样与封样登记" width="640px">
      <el-form :model="sealForm" label-width="100px">
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="封样编号" required><el-input v-model="sealForm.sealNo" placeholder="例如：SEAL-2026-0001" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="取样日期"><el-date-picker v-model="sealForm.samplingDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="取样数量"><el-input v-model="sealForm.sampleQuantity" placeholder="如：1组 / 3根" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="代表数量(吨)"><el-input-number v-model="sealForm.representativeQuantity" :min="0" :precision="2" :step="1" style="width:100%" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="取样人"><el-input v-model="sealForm.samplerName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="见证人"><el-input v-model="sealForm.witnessName" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12"><el-form-item label="见证单位"><el-input v-model="sealForm.witnessUnit" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="封样方式">
            <el-select v-model="sealForm.sealMethod" style="width:100%">
              <el-option label="铅封" value="铅封" />
              <el-option label="钢印" value="钢印" />
              <el-option label="贴封条" value="贴封条" />
            </el-select>
          </el-form-item></el-col>
        </el-row>
        <el-form-item label="封样照片">
          <el-input v-model="sealForm.sealPhotoUrl" placeholder="URL，可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sealVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSeal">确认封样</el-button>
      </template>
    </el-dialog>

    <!-- 送检 -->
    <el-dialog v-model="sendVisible" title="送检登记" width="520px">
      <el-form :model="sendForm" label-width="100px">
        <el-form-item label="检测机构" required>
          <el-select v-model="sendForm.labId" placeholder="请选择" filterable style="width:100%">
            <el-option v-for="l in labs" :key="l.id" :label="l.name" :value="l.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="送检方式">
          <el-radio-group v-model="sendForm.sendType">
            <el-radio value="现场送检">现场送检</el-radio>
            <el-radio value="快递寄送">快递寄送</el-radio>
            <el-radio value="检测方上门">检测方上门</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="预计完成日">
          <el-date-picker v-model="sendForm.expectedDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="送检备注">
          <el-input v-model="sendForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sendVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSend">确认送检</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="`取样任务详情 · ${detail?.taskNo || ''}`" size="78%">
      <template v-if="detail">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="任务单号">{{ detail.taskNo }}</el-descriptions-item>
          <el-descriptions-item label="验收单号">{{ detail.acceptanceOrderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(detail.status)" size="small">{{ statusLabel(detail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="工程项目" :span="2">{{ detail.projectName }}</el-descriptions-item>
          <el-descriptions-item label="供应商">{{ detail.supplierName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="材料">{{ detail.materialName }}</el-descriptions-item>
          <el-descriptions-item label="规格">{{ detail.specification || '-' }}</el-descriptions-item>
          <el-descriptions-item label="批号">{{ detail.batchNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="代表数量">{{ detail.representativeQuantity || '-' }} 吨</el-descriptions-item>
          <el-descriptions-item label="抽样数量">{{ detail.sampleQuantity || '-' }}</el-descriptions-item>
          <el-descriptions-item label="封样编号">{{ detail.sealNo || '尚未封样' }}</el-descriptions-item>
          <el-descriptions-item label="封样方式">{{ detail.sealMethod || '-' }}</el-descriptions-item>
          <el-descriptions-item label="检测机构">{{ detail.labName || '尚未指定' }}</el-descriptions-item>
          <el-descriptions-item label="取样人">{{ detail.samplerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="见证人">{{ detail.witnessName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="见证单位">{{ detail.witnessUnit || '-' }}</el-descriptions-item>
          <el-descriptions-item label="取样日期">{{ detail.samplingDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="3">{{ detail.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-tabs v-model="detailTab" class="detail-tabs" style="margin-top: 14px">
          <el-tab-pane :label="`📄 关联报告 (${relatedReports.length})`" name="reports">
            <el-table v-if="relatedReports.length" :data="relatedReports" border size="small">
              <el-table-column prop="reportNo" label="报告编号" width="180" />
              <el-table-column prop="labName" label="检测机构" min-width="160" show-overflow-tooltip />
              <el-table-column prop="testerName" label="检验员" width="100" align="center" />
              <el-table-column prop="approverName" label="批准人" width="100" align="center" />
              <el-table-column prop="reportDate" label="报告日期" width="120" align="center" />
              <el-table-column label="结论" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.conclusion === 'QUALIFIED' ? 'success' : (row.conclusion === 'UNQUALIFIED' ? 'danger' : 'info')" size="small">
                    {{ row.conclusion === 'QUALIFIED' ? '合格' : (row.conclusion === 'UNQUALIFIED' ? '不合格' : '检测中') }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="实验室接收后可在 F4 登记报告" :image-size="80" />
          </el-tab-pane>

          <el-tab-pane :label="`🔗 关联链路 (${relatedLinks.length})`" name="links">
            <el-table v-if="relatedLinks.length" :data="relatedLinks" border size="small">
              <el-table-column prop="linkType" label="关联类型" width="120">
                <template #default="{ row }">
                  <el-tag :type="row.linkType === 'PRIMARY' ? 'primary' : (row.linkType === 'RECHECK' ? 'warning' : 'info')" size="small">
                    {{ row.linkType === 'PRIMARY' ? '主报告' : (row.linkType === 'SUPPLEMENTARY' ? '补充' : (row.linkType === 'RECHECK' ? '复检' : '抽检')) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="reportNo" label="报告编号" width="180" />
              <el-table-column prop="acceptanceOrderNo" label="验收单号" width="180" />
              <el-table-column prop="operatorName" label="操作人" width="100" align="center" />
              <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
            </el-table>
            <el-empty v-else description="尚无关联关系，可在 F5 报告关联中建立" :image-size="80" />
          </el-tab-pane>

          <el-tab-pane label="📅 流转时间轴" name="timeline">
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
import {
  Search, Refresh, MagicStick, View, Lock, Promotion, Check, Clock, CircleCheck, Download
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'
import { samplingApi } from '@/api/sampling'
import { reportApi } from '@/api/report'
import { linkApi } from '@/api/link'
import { acceptanceApi } from '@/api/acceptance'
import { projectApi, labApi } from '@/api/basicdata'

const loading = ref(false), submitting = ref(false)
const rows = ref([]), total = ref(0)
const projects = ref([]), labs = ref([])
const passedAcceptances = ref([])
const statusCount = ref({ PENDING_SAMPLE: 0, SAMPLED: 0, SENT: 0, LAB_RECEIVED: 0 })

const query = reactive({ page: 1, size: 10, keyword: '', projectId: '', labId: '', status: '' })

const autoVisible = ref(false)
const autoForm = reactive({ acceptanceOrderId: null })

const sealVisible = ref(false)
const sealTarget = ref(null)
const sealForm = reactive({
  sealNo: '', sampleQuantity: '', representativeQuantity: 0, samplerName: '', witnessName: '', witnessUnit: '',
  samplingDate: '', sealMethod: '铅封', sealPhotoUrl: ''
})

const sendVisible = ref(false)
const sendTarget = ref(null)
const sendForm = reactive({ labId: null, sendType: '现场送检', expectedDate: '', remark: '' })

const detailVisible = ref(false)
const detail = ref(null)
const detailTab = ref('reports')
const relatedReports = ref([])
const relatedLinks = ref([])

const statusType = s => ({ PENDING_SAMPLE: 'warning', SAMPLED: 'primary', SENT: 'info', LAB_RECEIVED: 'success' }[s] || 'info')
const statusLabel = s => ({ PENDING_SAMPLE: '待取样', SAMPLED: '已取样', SENT: '已送检', LAB_RECEIVED: '已接收' }[s] || s || '-')

function rowClass({ row }) {
  if (row.status === 'PENDING_SAMPLE') return 'row-pending'
  if (row.status === 'LAB_RECEIVED') return 'row-done'
  return ''
}

const timelineData = computed(() => {
  if (!detail.value) return []
  const list = []
  list.push({ time: detail.value.createTime || '-', type: 'primary', title: '🔧 取样任务创建', desc: `由系统从验收单 ${detail.value.acceptanceOrderNo} 自动生成，材料：${detail.value.materialName}` })
  if (detail.value.sealNo) {
    list.push({ time: detail.value.samplingDate || '-', type: 'success', title: '🔒 已完成取样封样', desc: `封样编号：${detail.value.sealNo}，取样人：${detail.value.samplerName || '-'}，见证人：${detail.value.witnessName || '-'}` })
  } else {
    list.push({ time: '待执行', type: 'warning', title: '⏳ 待取样封样', desc: '请在列表中点击"取样封样"完成登记' })
  }
  if (detail.value.labName) {
    list.push({ time: detail.value.sendTime || '-', type: 'info', title: '🚚 已送检', desc: `送至 ${detail.value.labName} 开展检测` })
  } else {
    list.push({ time: '未开始', type: 'info', title: '⏸ 尚未送检', desc: '封样后可指定检测机构进行送检' })
  }
  if (detail.value.status === 'LAB_RECEIVED') {
    list.push({ time: detail.value.receiveTime || '-', type: 'success', title: '✅ 实验室已接收', desc: '可在 F4 登记报告中选择此任务' })
  } else if (detail.value.status === 'SENT') {
    list.push({ time: '等待', type: 'warning', title: '⏳ 等待实验室接收', desc: '送检后请通知实验室进行接收' })
  }
  if (relatedReports.value.length) {
    list.push({ time: '已登记', type: 'success', title: '📄 已出具检测报告', desc: `共 ${relatedReports.value.length} 份报告，合格 ${relatedReports.value.filter(r => r.conclusion === 'QUALIFIED').length} 份` })
  } else {
    list.push({ time: '未出具', type: 'info', title: '⏸ 尚未出具报告', desc: '实验室出具后可在 F4 登记' })
  }
  return list
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await samplingApi.page(query)
    rows.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { rows.value = []; total.value = 0 }
  finally { loading.value = false }
}

const loadStatusCount = async () => {
  try {
    const all = await samplingApi.page({ page: 1, size: 1000 })
    const records = all.data?.records || []
    statusCount.value = {
      PENDING_SAMPLE: records.filter(x => x.status === 'PENDING_SAMPLE').length,
      SAMPLED: records.filter(x => x.status === 'SAMPLED').length,
      SENT: records.filter(x => x.status === 'SENT').length,
      LAB_RECEIVED: records.filter(x => x.status === 'LAB_RECEIVED').length
    }
  } catch (e) {}
}

const handleSearch = () => { query.page = 1; loadData() }
const handleReset = () => { Object.assign(query, { page: 1, keyword: '', projectId: '', labId: '', status: '' }); loadData() }

const handleExport = () => {
  if (!rows.value.length) { ElMessage.warning('暂无数据可导出'); return }
  const headers = ['任务单号', '验收单号', '项目', '材料', '规格', '批号', '封样编号', '检测机构', '状态', '取样日期']
  const lines = [headers.join(',')]
  rows.value.forEach(r => {
    lines.push([
      r.taskNo, r.acceptanceOrderNo, `"${(r.projectName || '').replace(/"/g, '""')}"`,
      r.materialName, r.specification || '', r.batchNo || '',
      r.sealNo || '', `"${(r.labName || '').replace(/"/g, '""')}"`,
      statusLabel(r.status), r.samplingDate || ''
    ].join(','))
  })
  const csv = '\uFEFF' + lines.join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `取样任务_${new Date().toISOString().slice(0, 10)}.csv`
  a.click(); URL.revokeObjectURL(url)
  ElMessage.success('已导出 CSV')
}

const openAuto = async () => {
  try {
    const res = await acceptanceApi.page({ page: 1, size: 200, status: 'PASSED' })
    passedAcceptances.value = res.data?.records || []
  } catch (e) { passedAcceptances.value = [] }
  autoForm.acceptanceOrderId = null
  autoVisible.value = true
}

const handleAutoGenerate = async () => {
  if (!autoForm.acceptanceOrderId) { ElMessage.error('请选择验收单'); return }
  submitting.value = true
  try {
    const res = await samplingApi.autoGenerate(autoForm.acceptanceOrderId)
    ElMessage.success(`已生成 ${res.data?.length || 0} 个取样任务`)
    autoVisible.value = false
    loadData()
    loadStatusCount()
  } finally { submitting.value = false }
}

const openSeal = row => {
  sealTarget.value = row
  Object.assign(sealForm, {
    sealNo: '', sampleQuantity: '', representativeQuantity: 0, samplerName: '', witnessName: '', witnessUnit: '',
    samplingDate: new Date().toISOString().slice(0, 10), sealMethod: '铅封', sealPhotoUrl: ''
  })
  sealVisible.value = true
}
const handleSeal = async () => {
  if (!sealForm.sealNo) { ElMessage.error('请输入封样编号'); return }
  submitting.value = true
  try {
    await samplingApi.seal(sealTarget.value.id, sealForm)
    ElMessage.success('封样登记成功')
    sealVisible.value = false
    loadData()
    loadStatusCount()
  } finally { submitting.value = false }
}

const openSend = row => {
  sendTarget.value = row
  Object.assign(sendForm, { labId: null, sendType: '现场送检', expectedDate: '', remark: '' })
  sendVisible.value = true
}
const handleSend = async () => {
  if (!sendForm.labId) { ElMessage.error('请选择检测机构'); return }
  submitting.value = true
  try {
    await samplingApi.send(sendTarget.value.id, sendForm)
    ElMessage.success('已送检')
    sendVisible.value = false
    loadData()
    loadStatusCount()
  } finally { submitting.value = false }
}

const handleReceive = async row => {
  try {
    await ElMessageBox.confirm(`确认实验室已接收 [${row.taskNo}] 的样品？`, '提示', { type: 'info' })
    await samplingApi.receive(row.id)
    ElMessage.success('接收成功')
    loadData()
    loadStatusCount()
  } catch (e) {}
}

const openDetail = async row => {
  try {
    const res = await samplingApi.get(row.id)
    detail.value = res.data
    detailTab.value = 'reports'
    detailVisible.value = true
    loadRelated(res.data)
  } catch (e) {}
}

const loadRelated = async d => {
  relatedReports.value = []
  relatedLinks.value = []
  try {
    const [r, l] = await Promise.all([
      reportApi.bySamplingTask(d.id).catch(() => ({ data: [] })),
      linkApi.bySamplingTask(d.id).catch(() => ({ data: [] }))
    ])
    relatedReports.value = r.data || []
    relatedLinks.value = l.data || []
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
:deep(.row-pending) td { background: #fdf6ec !important; }
:deep(.row-done) td { background: #f0f9eb !important; }
</style>
