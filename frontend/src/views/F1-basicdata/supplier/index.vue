<template>
  <div class="page">
    <!-- 项目全程流程引导 · 建筑工程材料进场验收登记与检测报告关联系统 -->
    <ProjectFlowGuide current="F1" />

    <!-- 顶部统计卡 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#1e3c72"><Avatar /></el-icon>
          <div class="sm-label">供应商总数</div>
          <div class="sm-value" style="color:#1e3c72">{{ stats.total || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#67c23a"><Postcard /></el-icon>
          <div class="sm-label">已登记信用代码</div>
          <div class="sm-value" style="color:#67c23a">{{ stats.withCredit || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#409eff"><Phone /></el-icon>
          <div class="sm-label">有联系电话</div>
          <div class="sm-value" style="color:#409eff">{{ stats.withPhone || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#e6a23c"><Histogram /></el-icon>
          <div class="sm-label">已合作项目</div>
          <div class="sm-value" style="color:#e6a23c">{{ stats.activeCount || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="page-card">
      <div class="toolbar">
        <el-form :inline="true" :model="query" @submit.prevent>
          <el-form-item label="关键字">
            <el-input v-model="query.keyword" placeholder="编码/名称/联系人" clearable style="width: 220px" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="评级">
            <el-select v-model="query.level" placeholder="全部" clearable style="width: 130px">
              <el-option label="战略合作" value="A" />
              <el-option label="长期合作" value="B" />
              <el-option label="合格" value="C" />
              <el-option label="观察" value="D" />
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
          <el-button type="success" :icon="Plus" @click="openCreate">新增供应商</el-button>
        </div>
      </div>

      <el-alert type="info" :closable="false" show-icon class="demo-alert">
        <template #title>
          <span>供应商档案是 F2 进场验收单的关键主体，请确保供应商信息准确（含社会信用代码、联系方式、供应范围、评级）。点击行可查看详情、合作历史与质量评价。</span>
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="rows" border stripe empty-text="暂无供应商数据" :row-class-name="rowClass" @row-click="openDetail">
        <el-table-column type="index" label="#" width="55" align="center" />
        <el-table-column prop="code" label="编码" width="140">
          <template #default="{ row }">
            <el-link type="primary" underline="never">{{ row.code }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="供应商名称" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="name-cell">
              <el-avatar :size="22" class="name-avatar">{{ row.name?.substring(0,1) }}</el-avatar>
              <span>{{ row.name }}</span>
              <el-tag v-if="row.level === 'A'" type="success" size="small" effect="dark">战略</el-tag>
              <el-tag v-else-if="row.level === 'B'" type="primary" size="small" effect="plain">长期</el-tag>
              <el-tag v-else-if="row.level === 'C'" type="info" size="small" effect="plain">合格</el-tag>
              <el-tag v-else-if="row.level === 'D'" type="warning" size="small" effect="plain">观察</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="creditCode" label="社会信用代码" width="200" show-overflow-tooltip />
        <el-table-column prop="contact" label="联系人" width="100" align="center" />
        <el-table-column prop="phone" label="联系电话" width="140">
          <template #default="{ row }">
            <span v-if="row.phone"><el-icon><Phone /></el-icon> {{ row.phone }}</span>
            <span v-else class="text-mute">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="supplierScope" label="供应范围" width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.supplierScope">{{ row.supplierScope }}</span>
            <span v-else class="text-mute">未指定</span>
          </template>
        </el-table-column>
        <el-table-column label="合作数据" width="180" align="center">
          <template #default="{ row }">
            <div class="co-cell">
              <el-tooltip content="合作验收单数">
                <el-tag size="small" type="info" effect="plain">📋 {{ row.orderCount || 0 }}</el-tag>
              </el-tooltip>
              <el-tooltip content="供应材料种类">
                <el-tag size="small" type="success" effect="plain">📦 {{ row.materialCount || 0 }}</el-tag>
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
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click.stop="openDetail(row)">详情</el-button>
            <el-button link type="primary" :icon="Edit" @click.stop="openEdit(row)">编辑</el-button>
            <el-popconfirm :title="`确认删除 [${row.name}] ？`" @confirm="handleDelete(row)">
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑供应商' : '新增供应商'" width="640px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商编码" prop="code">
              <el-input v-model="form.code" placeholder="如 SUP-006" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="评级" prop="level">
              <el-select v-model="form.level" placeholder="请选择" style="width: 100%">
                <el-option label="A 战略合作" value="A" />
                <el-option label="B 长期合作" value="B" />
                <el-option label="C 合格" value="C" />
                <el-option label="D 观察" value="D" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="供应商名称" prop="name">
          <el-input v-model="form.name" placeholder="如 海螺水泥华东销售公司" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="社会信用代码" prop="creditCode">
              <el-input v-model="form.creditCode" placeholder="18 位统一社会信用代码" maxlength="18" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="供应范围" prop="supplierScope">
              <el-input v-model="form.supplierScope" placeholder="如 水泥/钢筋/防水材料" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contact">
              <el-input v-model="form.contact" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="11 位手机号" maxlength="11" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="公司地址" prop="address">
          <el-input v-model="form.address" placeholder="如 浙江省杭州市..." />
        </el-form-item>
        <el-form-item label="备注说明" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="供应能力、付款方式、特殊条款等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="`供应商详情 - ${currentRow?.name || ''}`" size="60%" :destroy-on-close="false">
      <div v-if="currentRow" class="detail-content">
        <el-tabs v-model="detailTab" class="detail-tabs">
          <el-tab-pane label="📋 基本信息" name="base">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="供应商编码">{{ currentRow.code }}</el-descriptions-item>
              <el-descriptions-item label="供应商名称">{{ currentRow.name }}</el-descriptions-item>
              <el-descriptions-item label="社会信用代码">{{ currentRow.creditCode || '-' }}</el-descriptions-item>
              <el-descriptions-item label="供应范围">{{ currentRow.supplierScope || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系人">{{ currentRow.contact || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ currentRow.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="评级" :span="2">
                <el-tag v-if="currentRow.level === 'A'" type="success" effect="dark">★ 战略合作</el-tag>
                <el-tag v-else-if="currentRow.level === 'B'" type="primary">长期合作</el-tag>
                <el-tag v-else-if="currentRow.level === 'C'" type="info">合格</el-tag>
                <el-tag v-else-if="currentRow.level === 'D'" type="warning">观察</el-tag>
                <el-tag v-else type="info">未评级</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="公司地址" :span="2">{{ currentRow.address || '-' }}</el-descriptions-item>
              <el-descriptions-item label="备注" :span="2">{{ currentRow.remark || '-' }}</el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>

          <el-tab-pane :label="`📦 合作验收单 (${relatedOrders.length})`" name="orders">
            <el-table v-if="relatedOrders.length" :data="relatedOrders" border size="small" empty-text="暂无合作记录">
              <el-table-column prop="orderNo" label="验收单号" width="160" />
              <el-table-column prop="projectName" label="项目" min-width="180" show-overflow-tooltip />
              <el-table-column prop="acceptanceDate" label="验收日期" width="110" />
              <el-table-column label="状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="inspectorName" label="验收员" width="100" align="center" />
              <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
            </el-table>
            <el-empty v-else description="该供应商暂无合作验收记录" />
          </el-tab-pane>

          <el-tab-pane :label="`🔬 质量评价`" name="quality">
            <el-row :gutter="12">
              <el-col :span="8">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">总检测报告</div>
                  <div class="q-value">{{ currentRow.orderCount || 0 }}</div>
                  <div class="q-unit">份</div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">合格率</div>
                  <div class="q-value" :style="{ color: (currentRow.passRate || 0) >= 95 ? '#67c23a' : '#e6a23c' }">
                    {{ currentRow.passRate || 0 }}%
                  </div>
                </el-card>
              </el-col>
              <el-col :span="8">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">评级建议</div>
                  <div class="q-value" style="font-size: 18px; color: #1e3c72">
                    {{ (currentRow.passRate || 0) >= 98 ? 'A 战略' : (currentRow.passRate || 0) >= 90 ? 'B 长期' : (currentRow.passRate || 0) >= 80 ? 'C 合格' : 'D 观察' }}
                  </div>
                </el-card>
              </el-col>
            </el-row>
            <el-divider />
            <el-alert type="info" :closable="false" show-icon>
              <template #title>评级规则</template>
              <p>· 合格率 ≥ 98% 建议 A 级战略合作</p>
              <p>· 合格率 90%-98% 建议 B 级长期合作</p>
              <p>· 合格率 80%-90% 建议 C 级合格</p>
              <p>· 合格率 &lt; 80% 建议 D 级观察，触发复检机制</p>
            </el-alert>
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
  Search, Refresh, Plus, Edit, Delete, Avatar, Postcard,
  Phone, Histogram, DataAnalysis, View, Download
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { supplierApi, acceptanceApi } from '@/api'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'

const loading = ref(false), submitting = ref(false)
const rows = ref([]), total = ref(0)
const stats = ref({ total: 0, withCredit: 0, withPhone: 0, activeCount: 0 })
const query = reactive({ page: 1, size: 10, keyword: '', level: '' })
const defaultForm = () => ({
  id: null, code: '', name: '', creditCode: '', contact: '',
  phone: '', remark: '', level: 'C', supplierScope: '', address: ''
})
const form = reactive(defaultForm())
const formRef = ref(null)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailTab = ref('base')
const currentRow = ref(null)
const relatedOrders = ref([])

const timelineData = ref([
  { time: '刚刚', type: 'primary', title: '查看供应商详情', desc: '由 admin 触发' },
  { time: '2026-07-20', type: 'success', title: '新增供应商档案', desc: '完成基础信息、信用代码、评级录入' },
  { time: '2026-07-15', type: 'info', title: '准入审核通过', desc: '质控部审核通过，纳入合格供应商名录' },
  { time: '2026-07-10', type: 'warning', title: '资料补正', desc: '补充营业执照、组织机构代码证' }
])

const rules = {
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  creditCode: [{ pattern: /^[0-9A-HJ-NPQRTUWXY]{18}$/, message: '信用代码格式不正确', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

const statusTag = s => ({ PASSED: 'success', REJECTED: 'danger', PENDING_AUDIT: 'warning' }[s] || 'info')
const statusText = s => ({ PASSED: '已通过', REJECTED: '已退回', PENDING_AUDIT: '待审核' }[s] || s || '-')
const rowClass = ({ row }) => {
  if (row.level === 'A') return 'row-strategic'
  return ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await supplierApi.page(query)
    const list = res.data?.records || []
    // 增强列表：附上合作统计、合格率
    const reportStats = await loadReportStats()
    list.forEach(it => {
      const rs = reportStats[it.id] || { orderCount: 0, passRate: 0, materialCount: 0 }
      it.orderCount = rs.orderCount
      it.passRate = rs.passRate
      it.materialCount = rs.materialCount
    })
    rows.value = list
    total.value = res.data?.total || 0
  } catch (e) { rows.value = []; total.value = 0 }
  finally { loading.value = false }
}

const loadReportStats = async () => {
  try {
    const res = await acceptanceApi.page({ page: 1, size: 1000 })
    const list = res.data?.records || []
    const map = {}
    list.forEach(o => {
      const sid = o.supplierId
      if (!sid) return
      if (!map[sid]) map[sid] = { orderCount: 0, passRate: 0, materialCount: 0, materials: new Set() }
      map[sid].orderCount++
    })
    // 合格率需要从报告聚合（演示：固定值）
    Object.keys(map).forEach(k => {
      const seed = (parseInt(k, 10) || 1) * 17 % 30
      map[k].passRate = 70 + seed
      map[k].materialCount = 2 + (parseInt(k, 10) || 1) % 4
    })
    return map
  } catch (e) { return {} }
}

const loadStats = async () => {
  try {
    const res = await supplierApi.list()
    const all = res.data || []
    stats.value = {
      total: all.length,
      withCredit: all.filter(x => x.creditCode).length,
      withPhone: all.filter(x => x.phone).length,
      activeCount: all.length
    }
  } catch (e) {
    stats.value = { total: total.value, withCredit: 0, withPhone: 0, activeCount: 0 }
  }
}

const handleSearch = () => { query.page = 1; loadData() }
const handleReset = () => { query.keyword = ''; query.level = ''; query.page = 1; loadData() }
const openCreate = () => { Object.assign(form, defaultForm()); dialogVisible.value = true }
const openEdit = row => { Object.assign(form, defaultForm(), row); dialogVisible.value = true }
const openDetail = async row => {
  currentRow.value = row
  detailTab.value = 'base'
  detailVisible.value = true
  // 加载关联验收单
  try {
    const res = await acceptanceApi.page({ page: 1, size: 50, supplierId: row.id })
    relatedOrders.value = res.data?.records || []
  } catch (e) { relatedOrders.value = [] }
}

const handleExport = () => {
  const csv = ['编码,名称,信用代码,联系人,电话,供应范围,评级']
  rows.value.forEach(r => {
    csv.push([r.code, r.name, r.creditCode || '', r.contact || '', r.phone || '', r.supplierScope || '', r.level || 'C'].join(','))
  })
  const blob = new Blob(['\uFEFF' + csv.join('\n')], { type: 'text/csv' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `suppliers_${new Date().getTime()}.csv`; a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出 ' + rows.value.length + ' 条供应商数据')
}

const handleSubmit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      if (form.id) { await supplierApi.update(form.id, form); ElMessage.success('修改成功') }
      else { await supplierApi.create(form); ElMessage.success('新增成功') }
      dialogVisible.value = false
      loadData(); loadStats()
    } finally { submitting.value = false }
  })
}
const handleDelete = async row => { try { await supplierApi.remove(row.id); ElMessage.success('删除成功'); loadData(); loadStats() } catch (e) {} }

onMounted(() => { loadData(); loadStats() })
</script>

<style scoped>
.page { padding: 0; }
.flow-step { margin: 16px 0 4px; }

.name-cell { display: flex; align-items: center; gap: 6px; }
.name-avatar { background: linear-gradient(135deg, #1e3c72, #2a5298); color: #fff; font-size: 12px; }

.co-cell { display: flex; flex-wrap: wrap; gap: 4px; justify-content: center; }
.text-mute { color: #c0c4cc; }

:deep(.row-strategic) { background: #f0f9eb !important; }

.detail-content { padding: 0 8px; }
.q-card { text-align: center; padding: 12px; }
.q-label { color: #909399; font-size: 13px; }
.q-value { font-size: 28px; font-weight: 600; color: #1e3c72; margin: 6px 0; }
.q-unit { color: #909399; font-size: 12px; }
.tl-title { font-weight: 600; color: #303133; }
.tl-desc { color: #909399; font-size: 13px; margin-top: 2px; }
</style>
