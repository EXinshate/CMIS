<template>
  <div class="page">
    <!-- 项目全程流程 -->
    <ProjectFlowGuide current="F2" />

    <!-- 顶部状态统计 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#e6a23c"><Clock /></el-icon>
          <div class="sm-label">待审核</div>
          <div class="sm-value" style="color:#e6a23c">{{ statusCount.PENDING_AUDIT }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#67c23a"><CircleCheck /></el-icon>
          <div class="sm-label">已通过</div>
          <div class="sm-value" style="color:#67c23a">{{ statusCount.PASSED }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#f56c6c"><CircleClose /></el-icon>
          <div class="sm-label">已退回</div>
          <div class="sm-value" style="color:#f56c6c">{{ statusCount.REJECTED }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#1e3c72"><Document /></el-icon>
          <div class="sm-label">累计验收单</div>
          <div class="sm-value" style="color:#1e3c72">{{ total }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <div class="toolbar">
        <el-form :inline="true" :model="query" @submit.prevent>
          <el-form-item label="关键字">
            <el-input v-model="query.keyword" placeholder="验收单号/项目/供应商" clearable style="width: 220px" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="工程项目">
            <el-select v-model="query.projectId" placeholder="全部" clearable filterable style="width: 200px">
              <el-option v-for="p in projects" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="供应商">
            <el-select v-model="query.supplierId" placeholder="全部" clearable filterable style="width: 180px">
              <el-option v-for="s in suppliers" :key="s.id" :label="s.name" :value="s.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="审核状态">
            <el-select v-model="query.status" placeholder="全部" clearable style="width: 130px">
              <el-option label="待审核" value="PENDING_AUDIT" />
              <el-option label="已通过" value="PASSED" />
              <el-option label="已退回" value="REJECTED" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
            <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="toolbar-right">
          <el-button :icon="Download" @click="handleExport">导出CSV</el-button>
          <el-button :icon="DataAnalysis" @click="loadStatusCount">刷新统计</el-button>
          <el-button type="primary" :icon="Plus" @click="openCreate">新建验收单</el-button>
        </div>
      </div>

      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px">
        <template #title>
          演示流程：通过 F1 创建项目/供应商/材料 → 在此新建验收单（需包含至少一条材料明细）→ 点击"通过"完成审核 → 在 F3 取样送检中"从验收单生成"取样任务
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="rows" border stripe empty-text="暂无验收单，请先在 F1 创建项目和材料" :row-class-name="rowClass" @row-click="openDetail">
        <el-table-column type="index" label="#" width="55" align="center" />
        <el-table-column prop="orderNo" label="验收单号" width="180">
          <template #default="{ row }">
            <el-link type="primary" underline="never" @click.stop="openDetail(row)">{{ row.orderNo }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="projectName" label="工程项目" min-width="200" show-overflow-tooltip />
        <el-table-column prop="supplierName" label="供应商" min-width="160" show-overflow-tooltip />
        <el-table-column label="材料明细" width="120" align="center">
          <template #default="{ row }">
            <el-tag size="small" type="info" effect="plain">📦 {{ row.itemCount || (row.items?.length || 0) }} 项</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="关键物资" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="(row.criticalCount || 0) > 0" type="danger" size="small">★ {{ row.criticalCount }}</el-tag>
            <el-tag v-else size="small" type="info" effect="plain">无</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="acceptanceDate" label="验收日期" width="120" align="center" />
        <el-table-column prop="inspectorName" label="登记人" width="100" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click.stop="openDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING_AUDIT'" link type="success" :icon="Check" @click.stop="openAudit(row, true)">通过</el-button>
            <el-button v-if="row.status === 'PENDING_AUDIT'" link type="warning" :icon="Close" @click.stop="openAudit(row, false)">退回</el-button>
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

    <!-- 新建验收单 -->
    <el-dialog v-model="createVisible" title="新建进场验收单 · 建筑工程材料进场验收登记与检测报告关联系统" width="960px" :close-on-click-modal="false">
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="100px">
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="工程项目" prop="projectId">
              <el-select v-model="createForm.projectId" placeholder="请选择" style="width:100%" filterable>
                <el-option v-for="p in projects" :key="p.id" :label="`${p.code} - ${p.name}`" :value="p.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应商" prop="supplierId">
              <el-select v-model="createForm.supplierId" placeholder="请选择" style="width:100%" filterable>
                <el-option v-for="s in suppliers" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="验收日期" prop="acceptanceDate">
              <el-date-picker v-model="createForm.acceptanceDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="交货方式">
              <el-select v-model="createForm.deliveryType" placeholder="可选" style="width:100%">
                <el-option label="现场送货" value="现场送货" />
                <el-option label="物流运输" value="物流运输" />
                <el-option label="厂家直发" value="厂家直发" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="车船号">
              <el-input v-model="createForm.vehicleNo" placeholder="运输车牌/船号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="现场验收人">
              <el-input v-model="createForm.siteInspector" placeholder="现场监理或材料员" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="createForm.remark" type="textarea" :rows="2" placeholder="如进场条件、质量初评等" />
        </el-form-item>

        <el-divider content-position="left">📦 进场材料明细</el-divider>
        <el-button type="primary" :icon="Plus" plain size="small" @click="addItem">添加材料</el-button>
        <el-button type="danger" :icon="Delete" plain size="small" :disabled="!createForm.items.length" @click="removeLastItem">删除最后一行</el-button>
        <el-tag style="margin-left: 8px" type="info" effect="plain">合计 {{ createForm.items.length }} 项，关键物资 {{ criticalItemCount(createForm.items) }} 项</el-tag>

        <el-table :data="createForm.items" border size="small" style="margin-top:10px" empty-text="请添加材料">
          <el-table-column label="序号" type="index" width="60" align="center" />
          <el-table-column label="材料" min-width="220">
            <template #default="{ row, $index }">
              <el-select v-model="row.materialId" placeholder="选择材料" filterable style="width:100%" @change="(v) => onMaterialChange($index, v)">
                <el-option v-for="m in materials" :key="m.id" :label="`${m.code} / ${m.name}${m.spec ? ' / ' + m.spec : ''}${m.critical ? ' ★关键' : ''}`" :value="m.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="关键" width="60" align="center">
            <template #default="{ row }">
              <el-tag v-if="isMaterialCritical(row.materialId)" type="danger" size="small">★</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="进场数量" width="120">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="0" :precision="2" :step="0.5" controls-position="right" style="width:100%" />
            </template>
          </el-table-column>
          <el-table-column label="批号" width="140">
            <template #default="{ row }"><el-input v-model="row.batchNo" placeholder="出厂批号" /></template>
          </el-table-column>
          <el-table-column label="合格证编号" width="180">
            <template #default="{ row }"><el-input v-model="row.certificateNo" /></template>
          </el-table-column>
          <el-table-column label="操作" width="70" align="center">
            <template #default="{ $index }">
              <el-button link type="danger" :icon="Delete" @click="createForm.items.splice($index, 1)" />
            </template>
          </el-table-column>
        </el-table>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmitCreate">提交登记</el-button>
      </template>
    </el-dialog>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" :title="auditForm.pass ? '审核通过' : '审核退回'" width="520px">
      <el-form :model="auditForm" label-width="80px">
        <el-form-item label="验收单">
          <el-tag>{{ auditTarget?.orderNo }} · {{ auditTarget?.projectName }}</el-tag>
        </el-form-item>
        <el-form-item label="材料数">
          <el-tag type="info">{{ auditTarget?.items?.length || auditTarget?.itemCount || 0 }} 项</el-tag>
        </el-form-item>
        <el-form-item label="审核意见" prop="auditOpinion">
          <el-input v-model="auditForm.auditOpinion" type="textarea" :rows="4" placeholder="如：资料齐全，准予进场 / 缺少合格证，请补充" />
        </el-form-item>
        <el-form-item label="审核人">
          <el-input v-model="auditForm.auditorName" placeholder="默认当前用户" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button :type="auditForm.pass ? 'success' : 'warning'" :loading="submitting" @click="handleSubmitAudit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="`验收单详情 · ${detail?.orderNo || ''}`" size="78%" :destroy-on-close="false">
      <template v-if="detail">
        <!-- 顶部关键信息 -->
        <el-descriptions :column="3" border>
          <el-descriptions-item label="验收单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="验收日期">{{ detail.acceptanceDate }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(detail.status)" size="small">{{ statusLabel(detail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="工程项目" :span="2">{{ detail.projectName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="供应商">{{ detail.supplierName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="登记人">{{ detail.inspectorName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="现场验收人">{{ detail.siteInspector || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核人">{{ detail.auditorName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="交货方式">{{ detail.deliveryType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="车船号">{{ detail.vehicleNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核意见" :span="3">{{ detail.auditOpinion || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="3">{{ detail.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <!-- Tabs -->
        <el-tabs v-model="detailTab" class="detail-tabs" style="margin-top: 14px">
          <!-- 材料明细 -->
          <el-tab-pane label="📦 进场材料明细" name="items">
            <div class="stat-bar">
              <el-tag type="info" effect="plain">材料总数 {{ items.length }}</el-tag>
              <el-tag type="danger" effect="plain">★ 关键物资 {{ criticalCount }}</el-tag>
              <el-tag type="success" effect="plain">普通物资 {{ items.length - criticalCount }}</el-tag>
              <el-tag type="warning" effect="plain">取样任务 {{ relatedTasks.length }} 个</el-tag>
            </div>
            <el-table :data="items" border size="small" empty-text="暂无材料明细">
              <el-table-column type="index" label="#" width="50" align="center" />
              <el-table-column prop="materialCode" label="编码" width="140" />
              <el-table-column prop="materialName" label="材料" min-width="160" />
              <el-table-column prop="spec" label="规格" width="120" />
              <el-table-column prop="unit" label="单位" width="70" align="center" />
              <el-table-column prop="quantity" label="数量" width="100" align="right" />
              <el-table-column label="是否关键" width="80" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.critical" type="danger" size="small">★ 关键</el-tag>
                  <el-tag v-else size="small" type="info" effect="plain">普通</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="batchNo" label="出厂批号" width="140" />
              <el-table-column prop="certificateNo" label="合格证号" width="180" />
              <el-table-column label="取样状态" width="120" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.samplingStatus === 'DONE'" type="success" size="small">已取样</el-tag>
                  <el-tag v-else-if="row.samplingStatus === 'PARTIAL'" type="warning" size="small">部分取样</el-tag>
                  <el-tag v-else type="info" effect="plain" size="small">未取样</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 关联取样任务 -->
          <el-tab-pane :label="`🔬 关联取样任务 (${relatedTasks.length})`" name="sampling">
            <el-table v-if="relatedTasks.length" :data="relatedTasks" border size="small">
              <el-table-column prop="taskNo" label="任务单号" width="180" />
              <el-table-column prop="materialName" label="材料" min-width="160" />
              <el-table-column prop="sealNo" label="封样编号" width="180" />
              <el-table-column prop="labName" label="检测机构" min-width="160" show-overflow-tooltip />
              <el-table-column label="状态" width="120" align="center">
                <template #default="{ row }">
                  <el-tag size="small" :type="row.status === 'LAB_RECEIVED' ? 'success' : (row.status === 'SENT' ? 'info' : 'warning')">
                    {{ samplingStatusLabel(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="该验收单下尚未生成取样任务" :image-size="80" />
          </el-tab-pane>

          <!-- 关联检测报告 -->
          <el-tab-pane :label="`📄 关联报告 (${relatedReports.length})`" name="reports">
            <el-table v-if="relatedReports.length" :data="relatedReports" border size="small">
              <el-table-column prop="reportNo" label="报告编号" width="180" />
              <el-table-column prop="materialName" label="材料" min-width="160" />
              <el-table-column prop="labName" label="检测机构" min-width="160" show-overflow-tooltip />
              <el-table-column prop="reportDate" label="报告日期" width="120" align="center" />
              <el-table-column label="结论" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.conclusion === 'QUALIFIED' ? 'success' : (row.conclusion === 'UNQUALIFIED' ? 'danger' : 'info')" size="small">
                    {{ row.conclusion === 'QUALIFIED' ? '合格' : (row.conclusion === 'UNQUALIFIED' ? '不合格' : '检测中') }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="尚未生成检测报告" :image-size="80" />
          </el-tab-pane>

          <!-- 操作流水时间轴 -->
          <el-tab-pane label="📅 操作流水" name="timeline">
            <el-timeline>
              <el-timeline-item v-for="(t, i) in timelineData" :key="i" :timestamp="t.time" :type="t.type" :hollow="i !== timelineData.length - 1" placement="top">
                <div class="tl-title">{{ t.title }}</div>
                <div class="tl-desc">{{ t.desc }}</div>
                <el-tag v-if="t.tag" size="small" :type="t.tagType || 'info'" effect="plain" style="margin-top:4px">{{ t.tag }}</el-tag>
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
  Search, Refresh, Plus, Delete, View, Check, Close, Clock, CircleCheck, CircleClose, Document, Download, DataAnalysis
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'
import { acceptanceApi } from '@/api/acceptance'
import { samplingApi } from '@/api/sampling'
import { reportApi } from '@/api/report'
import { projectApi, supplierApi, materialApi } from '@/api/basicdata'

const loading = ref(false), submitting = ref(false)
const rows = ref([]), total = ref(0)
const projects = ref([]), suppliers = ref([]), materials = ref([])
const statusCount = ref({ PENDING_AUDIT: 0, PASSED: 0, REJECTED: 0 })

const query = reactive({ page: 1, size: 10, keyword: '', projectId: '', supplierId: '', status: '' })

const createVisible = ref(false)
const createFormRef = ref(null)
const defaultCreate = () => ({
  projectId: null, supplierId: null, acceptanceDate: '', deliveryType: '',
  vehicleNo: '', siteInspector: '', remark: '', items: []
})
const createForm = reactive(defaultCreate())
const createRules = {
  projectId: [{ required: true, message: '请选择项目', trigger: 'change' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  acceptanceDate: [{ required: true, message: '请选择验收日期', trigger: 'change' }]
}

const auditVisible = ref(false)
const auditTarget = ref(null)
const auditForm = reactive({ pass: true, auditOpinion: '', auditorName: '' })

const detailVisible = ref(false)
const detail = ref(null)
const detailTab = ref('items')
const relatedTasks = ref([])
const relatedReports = ref([])

const statusType = s => ({ PENDING_AUDIT: 'warning', PASSED: 'success', REJECTED: 'danger' }[s] || 'info')
const statusLabel = s => ({ PENDING_AUDIT: '待审核', PASSED: '已通过', REJECTED: '已退回' }[s] || s || '-')
const samplingStatusLabel = s => ({ PENDING_SAMPLE: '待取样', SAMPLED: '已取样', SENT: '已送检', LAB_RECEIVED: '已接收' }[s] || s || '-')

const items = computed(() => detail.value?.items || [])
const criticalCount = computed(() => items.value.filter(i => i.critical).length)

function isMaterialCritical(materialId) {
  const m = materials.value.find(x => x.id === materialId)
  return !!m?.critical
}

function criticalItemCount(arr) {
  return arr.filter(i => isMaterialCritical(i.materialId)).length
}

function rowClass({ row }) {
  if (row.status === 'REJECTED') return 'row-rejected'
  if (row.status === 'PASSED' && (row.criticalCount || 0) > 0) return 'row-critical'
  return ''
}

const timelineData = computed(() => {
  if (!detail.value) return []
  const list = []
  list.push({ time: detail.value.createTime || detail.value.acceptanceDate, type: 'primary', title: '📝 验收单登记', desc: `由 ${detail.value.inspectorName || '登记人'} 创建，材料数 ${items.value.length} 项，关键物资 ${criticalCount.value} 项` })
  if (detail.value.auditorName) {
    list.push({
      time: detail.value.auditTime || detail.value.updateTime || '-',
      type: detail.value.status === 'REJECTED' ? 'danger' : 'success',
      title: detail.value.status === 'REJECTED' ? '❌ 审核退回' : '✅ 审核通过',
      desc: `审核人：${detail.value.auditorName}。意见：${detail.value.auditOpinion || '-'}`
    })
  } else {
    list.push({ time: '待审核', type: 'warning', title: '⏳ 等待审核', desc: '请在列表中点击"通过"或"退回"完成审核' })
  }
  if (relatedTasks.value.length) {
    list.push({ time: '已生成', type: 'info', title: '🔬 已生成取样任务', desc: `共 ${relatedTasks.value.length} 个取样任务，部分任务可继续送检` })
  } else {
    list.push({ time: '未开始', type: 'info', title: '⏸ 尚未生成取样任务', desc: '通过审核后，可到 F3 取样送检模块"从验收单生成"' })
  }
  if (relatedReports.value.length) {
    list.push({ time: '已出具', type: 'success', title: '📄 已出具检测报告', desc: `共 ${relatedReports.value.length} 份报告，合格 ${relatedReports.value.filter(r => r.conclusion === 'QUALIFIED').length} 份` })
  } else {
    list.push({ time: '未出具', type: 'info', title: '⏸ 尚未出具报告', desc: '实验室接收样品后可登记报告' })
  }
  return list
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await acceptanceApi.page(query)
    rows.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { rows.value = []; total.value = 0 }
  finally { loading.value = false }
}

const loadStatusCount = async () => {
  try {
    const all = await acceptanceApi.page({ page: 1, size: 1000 })
    const records = all.data?.records || []
    statusCount.value = {
      PENDING_AUDIT: records.filter(x => x.status === 'PENDING_AUDIT').length,
      PASSED: records.filter(x => x.status === 'PASSED').length,
      REJECTED: records.filter(x => x.status === 'REJECTED').length
    }
  } catch (e) {}
}

const handleSearch = () => { query.page = 1; loadData() }
const handleReset = () => { Object.assign(query, { page: 1, keyword: '', projectId: '', supplierId: '', status: '' }); loadData() }

const handleExport = () => {
  if (!rows.value.length) { ElMessage.warning('暂无数据可导出'); return }
  const headers = ['验收单号', '项目', '供应商', '验收日期', '登记人', '材料数', '关键物资', '状态', '备注']
  const lines = [headers.join(',')]
  rows.value.forEach(r => {
    lines.push([
      r.orderNo,
      `"${(r.projectName || '').replace(/"/g, '""')}"`,
      `"${(r.supplierName || '').replace(/"/g, '""')}"`,
      r.acceptanceDate,
      r.inspectorName,
      r.itemCount || (r.items?.length || 0),
      r.criticalCount || 0,
      statusLabel(r.status),
      `"${(r.remark || '').replace(/"/g, '""')}"`
    ].join(','))
  })
  const csv = '\uFEFF' + lines.join('\n')
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `验收单_${new Date().toISOString().slice(0, 10)}.csv`
  a.click(); URL.revokeObjectURL(url)
  ElMessage.success('已导出 CSV')
}

const openCreate = () => {
  Object.assign(createForm, defaultCreate(), { acceptanceDate: new Date().toISOString().slice(0, 10) })
  createForm.items = []
  addItem()
  createVisible.value = true
}

const addItem = () => {
  createForm.items.push({ materialId: null, quantity: 1, batchNo: '', certificateNo: '' })
}
const removeLastItem = () => {
  if (createForm.items.length) createForm.items.pop()
}
const onMaterialChange = (idx, val) => {
  // 自动填充批号提示（占位）
  void idx; void val
}

const handleSubmitCreate = () => {
  createFormRef.value.validate(async valid => {
    if (!valid) return
    if (!createForm.items.length) { ElMessage.error('请至少添加一条材料明细'); return }
    if (createForm.items.some(i => !i.materialId)) { ElMessage.error('请选择所有材料'); return }
    submitting.value = true
    try {
      await acceptanceApi.create(createForm)
      ElMessage.success('登记成功')
      createVisible.value = false
      loadData()
      loadStatusCount()
    } finally { submitting.value = false }
  })
}

const openAudit = (row, pass) => {
  auditTarget.value = row
  Object.assign(auditForm, { pass, auditOpinion: '', auditorName: '' })
  auditVisible.value = true
}
const handleSubmitAudit = async () => {
  if (!auditTarget.value) return
  if (!auditForm.auditOpinion) {
    try { await ElMessageBox.confirm('未填写审核意见，确定继续？', '提示', { type: 'warning' }) } catch (e) { return }
  }
  submitting.value = true
  try {
    await acceptanceApi.audit(auditTarget.value.id, auditForm)
    ElMessage.success('审核完成')
    auditVisible.value = false
    loadData()
    loadStatusCount()
  } finally { submitting.value = false }
}

const openDetail = async row => {
  try {
    const res = await acceptanceApi.get(row.id)
    detail.value = res.data
    detailTab.value = 'items'
    detailVisible.value = true
    // 关联数据
    loadRelated(res.data)
  } catch (e) {}
}

const loadRelated = async d => {
  relatedTasks.value = []
  relatedReports.value = []
  try {
    const [tasks, reports] = await Promise.all([
      samplingApi.page({ page: 1, size: 50, acceptanceOrderId: d.id }),
      reportApi.page({ page: 1, size: 50 })
    ])
    relatedTasks.value = (tasks.data?.records || []).filter(t => t.acceptanceOrderId === d.id)
    relatedReports.value = (reports.data?.records || []).filter(r => r.acceptanceOrderId === d.id || relatedTasks.value.some(t => t.id === r.samplingTaskId))
  } catch (e) {}
}

const loadDicts = async () => {
  try {
    const [pj, sp, mt] = await Promise.all([projectApi.list(), supplierApi.list(), materialApi.list()])
    projects.value = pj.data || []
    suppliers.value = sp.data || []
    materials.value = mt.data || []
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
.stat-bar { display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; }
.tl-title { font-weight: bold; color: #1e3c72; }
.tl-desc { color: #606266; font-size: 13px; margin-top: 2px; }
:deep(.row-rejected) td { background: #fef0f0 !important; }
:deep(.row-critical) td { background: #fdf6ec !important; }
</style>
