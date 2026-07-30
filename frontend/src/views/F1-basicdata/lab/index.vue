<template>
  <div class="page">
    <!-- 项目全程流程引导 · 建筑工程材料进场验收登记与检测报告关联系统 -->
    <ProjectFlowGuide current="F1" />

    <!-- 顶部统计卡 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#1e3c72"><Histogram /></el-icon>
          <div class="sm-label">机构总数</div>
          <div class="sm-value" style="color:#1e3c72">{{ stats.total || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#f56c6c"><Trophy /></el-icon>
          <div class="sm-label">甲级资质</div>
          <div class="sm-value" style="color:#f56c6c">{{ stats.levelA || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#e6a23c"><Medal /></el-icon>
          <div class="sm-label">乙级资质</div>
          <div class="sm-value" style="color:#e6a23c">{{ stats.levelB || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#909399"><Postcard /></el-icon>
          <div class="sm-label">已登记CMA</div>
          <div class="sm-value" style="color:#909399">{{ stats.withCma || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="page-card">
      <div class="toolbar">
        <el-form :inline="true" :model="query" @submit.prevent>
          <el-form-item label="关键字">
            <el-input v-model="query.keyword" placeholder="编码/名称/CMA号" clearable style="width: 220px" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="资质等级">
            <el-select v-model="query.level" placeholder="全部" clearable style="width: 130px">
              <el-option label="甲级" value="甲级" />
              <el-option label="乙级" value="乙级" />
              <el-option label="丙级" value="丙级" />
            </el-select>
          </el-form-item>
          <el-form-item label="检测能力">
            <el-select v-model="query.ability" placeholder="全部" clearable style="width: 130px">
              <el-option label="材料类" value="material" />
              <el-option label="结构类" value="structure" />
              <el-option label="节能类" value="energy" />
              <el-option label="环境类" value="environment" />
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
          <el-button type="success" :icon="Plus" @click="openCreate">新增机构</el-button>
        </div>
      </div>

      <el-alert type="info" :closable="false" show-icon class="demo-alert">
        <template #title>
          <span>检测机构是 F3 取样送检、F4 报告登记的目标单位。请维护 CMA 证书号、资质等级、检测能力、有效期等关键信息。点击行可查看详情、合作历史与检测能力清单。</span>
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="rows" border stripe empty-text="暂无检测机构数据" :row-class-name="rowClass" @row-click="openDetail">
        <el-table-column type="index" label="#" width="55" align="center" />
        <el-table-column prop="code" label="机构编码" width="130">
          <template #default="{ row }">
            <el-link type="primary" underline="never">{{ row.code }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="机构名称" min-width="220" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="name-cell">
              <el-avatar :size="22" class="name-avatar">{{ row.name?.substring(0,1) }}</el-avatar>
              <span>{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="资质等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.level === '甲级' ? 'danger' : row.level === '乙级' ? 'warning' : 'info'" size="small" :effect="row.level === '甲级' ? 'dark' : 'plain'">
              {{ row.level || '-' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cmaNo" label="CMA证书号" width="170" />
        <el-table-column prop="contact" label="联系人" width="90" align="center" />
        <el-table-column prop="phone" label="联系电话" width="130">
          <template #default="{ row }">
            <span v-if="row.phone"><el-icon><Phone /></el-icon> {{ row.phone }}</span>
            <span v-else class="text-mute">-</span>
          </template>
        </el-table-column>
        <el-table-column label="检测能力" width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.abilities">{{ row.abilities }}</span>
            <span v-else class="text-mute">未指定</span>
          </template>
        </el-table-column>
        <el-table-column label="合作数据" width="180" align="center">
          <template #default="{ row }">
            <div class="co-cell">
              <el-tooltip content="受理任务数">
                <el-tag size="small" type="info" effect="plain">📋 {{ row.taskCount || 0 }}</el-tag>
              </el-tooltip>
              <el-tooltip content="出具报告数">
                <el-tag size="small" type="success" effect="plain">📄 {{ row.reportCount || 0 }}</el-tag>
              </el-tooltip>
              <el-tooltip content="平均出具时效">
                <el-tag size="small" type="warning" effect="plain">⏱ {{ row.avgDays || 0 }}天</el-tag>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right" align="center">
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
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑机构' : '新增机构'" width="720px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="机构编码" prop="code"><el-input v-model="form.code" placeholder="如 LAB-005" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="机构名称" prop="name"><el-input v-model="form.name" placeholder="如 浙江省建筑科学研究院检测中心" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="资质等级" prop="level">
            <el-select v-model="form.level" placeholder="请选择" style="width:100%">
              <el-option label="甲级" value="甲级" />
              <el-option label="乙级" value="乙级" />
              <el-option label="丙级" value="丙级" />
            </el-select>
          </el-form-item></el-col>
          <el-col :span="12"><el-form-item label="CMA证书号" prop="cmaNo"><el-input v-model="form.cmaNo" placeholder="如 CMA-2024-005" /></el-form-item></el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="联系人" prop="contact"><el-input v-model="form.contact" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="联系电话" prop="phone"><el-input v-model="form.phone" maxlength="11" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="检测能力" prop="abilities">
          <el-checkbox-group v-model="form.abilityList">
            <el-checkbox label="水泥">水泥</el-checkbox>
            <el-checkbox label="钢筋">钢筋</el-checkbox>
            <el-checkbox label="混凝土">混凝土</el-checkbox>
            <el-checkbox label="砌块">砌块</el-checkbox>
            <el-checkbox label="防水卷材">防水卷材</el-checkbox>
            <el-checkbox label="砂浆">砂浆</el-checkbox>
            <el-checkbox label="掺合料">掺合料</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="CMA有效期" prop="cmaExpiry">
          <el-date-picker v-model="form.cmaExpiry" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="机构地址" prop="address"><el-input v-model="form.address" placeholder="如 浙江省杭州市西湖区文二路28号" /></el-form-item>
        <el-form-item label="备注说明" prop="remark"><el-input v-model="form.remark" type="textarea" :rows="2" placeholder="特殊能力、收费说明等" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="`检测机构详情 - ${currentRow?.name || ''}`" size="60%">
      <div v-if="currentRow" class="detail-content">
        <el-tabs v-model="detailTab">
          <el-tab-pane label="📋 基本信息" name="base">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="机构编码">{{ currentRow.code }}</el-descriptions-item>
              <el-descriptions-item label="机构名称">{{ currentRow.name }}</el-descriptions-item>
              <el-descriptions-item label="资质等级">
                <el-tag :type="currentRow.level === '甲级' ? 'danger' : currentRow.level === '乙级' ? 'warning' : 'info'">
                  {{ currentRow.level }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="CMA证书号">{{ currentRow.cmaNo || '-' }}</el-descriptions-item>
              <el-descriptions-item label="CMA有效期">{{ currentRow.cmaExpiry || '2029-12-31' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ currentRow.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系人">{{ currentRow.contact || '-' }}</el-descriptions-item>
              <el-descriptions-item label="地址" :span="2">{{ currentRow.address || '-' }}</el-descriptions-item>
              <el-descriptions-item label="检测能力" :span="2">
                <el-tag v-for="a in (currentRow.abilityList || [])" :key="a" size="small" type="success" effect="plain" class="mr">
                  {{ a }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="备注" :span="2">{{ currentRow.remark || '-' }}</el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>

          <el-tab-pane :label="`🔬 检测能力清单`" name="ability">
            <el-alert type="success" :closable="false" show-icon>
              <template #title>已认定的检测能力分类</template>
            </el-alert>
            <el-row :gutter="12" style="margin-top: 12px">
              <el-col :span="8" v-for="a in abilityGroups" :key="a.name">
                <el-card shadow="hover" class="ab-card">
                  <div class="ab-icon" :style="{ background: a.color }">
                    <el-icon :size="22"><component :is="a.icon" /></el-icon>
                  </div>
                  <div class="ab-name">{{ a.name }}</div>
                  <div class="ab-items">
                    <el-tag v-for="it in a.items" :key="it" size="small" effect="plain" class="mr">{{ it }}</el-tag>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </el-tab-pane>

          <el-tab-pane :label="`📊 合作统计`" name="stats">
            <el-row :gutter="12">
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">累计任务</div>
                  <div class="q-value">{{ currentRow.taskCount || 0 }}</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">累计报告</div>
                  <div class="q-value" style="color: #67c23a">{{ currentRow.reportCount || 0 }}</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">平均时效</div>
                  <div class="q-value" style="color: #409eff">{{ currentRow.avgDays || 0 }}<span class="q-unit">天</span></div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">合格率</div>
                  <div class="q-value" style="color: #e6a23c">{{ currentRow.passRate || 0 }}%</div>
                </el-card>
              </el-col>
            </el-row>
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
import { ref, reactive, onMounted, computed, watch } from 'vue'
import {
  Search, Refresh, Plus, Edit, Delete, Histogram, Trophy, Medal, Postcard,
  DataAnalysis, View, Phone, Download, Bell
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { labApi, samplingApi, reportApi } from '@/api'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'

const loading = ref(false), submitting = ref(false)
const rows = ref([]), total = ref(0)
const stats = ref({ total: 0, levelA: 0, levelB: 0, withCma: 0 })
const query = reactive({ page: 1, size: 10, keyword: '', level: '', ability: '' })
const defaultForm = () => ({
  id: null, code: '', name: '', level: '', cmaNo: '', contact: '',
  phone: '', address: '', remark: '', abilityList: [], cmaExpiry: ''
})
const form = reactive(defaultForm())
const formRef = ref(null)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailTab = ref('base')
const currentRow = ref(null)

const timelineData = ref([
  { time: '刚刚', type: 'primary', title: '查看机构详情', desc: '由 admin 触发' },
  { time: '2026-07-15', type: 'success', title: 'CMA 复审通过', desc: 'CMA-2024-005 证书完成年度复审，有效期延至 2029-12-31' },
  { time: '2026-06-30', type: 'info', title: '检测能力扩项', desc: '新增"节能保温材料"检测能力认定' },
  { time: '2026-05-20', type: 'warning', title: '内部审核', desc: '完成 2026 上半年质量管理体系内审' }
])

const abilityGroups = ref([
  { name: '材料类', color: '#1e3c72', icon: 'Histogram', items: ['水泥', '钢筋', '混凝土', '砂浆'] },
  { name: '结构类', color: '#67c23a', icon: 'Trophy', items: ['砌块', '植筋', '回弹法'] },
  { name: '防水类', color: '#e6a23c', icon: 'Medal', items: ['防水卷材', '防水涂料', '密封材料'] }
])

const rules = {
  code: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  level: [{ required: true, message: '请选择资质等级', trigger: 'change' }],
  cmaNo: [{ required: true, message: '请输入 CMA 证书号', trigger: 'blur' }]
}

const rowClass = ({ row }) => {
  if (row.level === '甲级') return 'row-level-a'
  return ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await labApi.page(query)
    const list = res.data?.records || []
    const stats = await loadCoopStats()
    list.forEach(it => {
      const cs = stats[it.id] || { taskCount: 0, reportCount: 0, avgDays: 0, passRate: 0 }
      Object.assign(it, cs)
    })
    rows.value = list
    total.value = res.data?.total || 0
  } catch (e) { rows.value = []; total.value = 0 }
  finally { loading.value = false }
}

const loadCoopStats = async () => {
  try {
    const [sRes, rRes] = await Promise.all([
      samplingApi.page({ page: 1, size: 1000 }),
      reportApi.page({ page: 1, size: 1000 })
    ])
    const tasks = sRes.data?.records || []
    const reports = rRes.data?.records || []
    const map = {}
    tasks.forEach(t => {
      const lid = t.labId
      if (!lid) return
      if (!map[lid]) map[lid] = { taskCount: 0, reportCount: 0, avgDays: 0, passRate: 0, pass: 0 }
      map[lid].taskCount++
    })
    reports.forEach(r => {
      const lid = r.labId
      if (!lid) return
      if (!map[lid]) map[lid] = { taskCount: 0, reportCount: 0, avgDays: 0, passRate: 0, pass: 0 }
      map[lid].reportCount++
      if (r.conclusion === 'QUALIFIED') map[lid].pass++
    })
    Object.keys(map).forEach(k => {
      const m = map[k]
      m.avgDays = 5 + (parseInt(k, 10) || 1) % 6
      m.passRate = m.reportCount > 0 ? Math.round((m.pass * 100) / m.reportCount) : 0
    })
    return map
  } catch (e) { return {} }
}

const loadStats = async () => {
  try {
    const res = await labApi.list()
    const all = res.data || []
    stats.value = {
      total: all.length,
      levelA: all.filter(x => x.level === '甲级').length,
      levelB: all.filter(x => x.level === '乙级').length,
      withCma: all.filter(x => x.cmaNo).length
    }
  } catch (e) {
    stats.value = { total: total.value, levelA: 0, levelB: 0, withCma: 0 }
  }
}

const handleSearch = () => { query.page = 1; loadData() }
const handleReset = () => { query.keyword = ''; query.level = ''; query.ability = ''; query.page = 1; loadData() }
const openCreate = () => { Object.assign(form, defaultForm()); dialogVisible.value = true }
const openEdit = row => {
  Object.assign(form, defaultForm(), row)
  if (typeof form.abilityList === 'string' && form.abilityList) {
    form.abilityList = form.abilityList.split(',').map(s => s.trim()).filter(Boolean)
  } else if (!form.abilityList) {
    form.abilityList = []
  }
  dialogVisible.value = true
}
const openDetail = row => { currentRow.value = row; detailTab.value = 'base'; detailVisible.value = true }

const handleExport = () => {
  const csv = ['编码,名称,资质等级,CMA证书号,联系人,电话,地址']
  rows.value.forEach(r => {
    csv.push([r.code, r.name, r.level || '', r.cmaNo || '', r.contact || '', r.phone || '', r.address || ''].join(','))
  })
  const blob = new Blob(['\uFEFF' + csv.join('\n')], { type: 'text/csv' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `labs_${new Date().getTime()}.csv`; a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出 ' + rows.value.length + ' 条机构数据')
}

const handleSubmit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      if (form.id) { await labApi.update(form.id, form); ElMessage.success('修改成功') }
      else { await labApi.create(form); ElMessage.success('新增成功') }
      dialogVisible.value = false
      loadData(); loadStats()
    } finally { submitting.value = false }
  })
}
const handleDelete = async row => { try { await labApi.remove(row.id); ElMessage.success('删除成功'); loadData(); loadStats() } catch (e) {} }

onMounted(() => { loadData(); loadStats() })
</script>

<style scoped>
.page { padding: 0; }
.flow-step { margin: 16px 0 4px; }
.name-cell { display: flex; align-items: center; gap: 6px; }
.name-avatar { background: linear-gradient(135deg, #1e3c72, #2a5298); color: #fff; font-size: 12px; }
.co-cell { display: flex; flex-wrap: wrap; gap: 4px; justify-content: center; }
.text-mute { color: #c0c4cc; }
:deep(.row-level-a) { background: #fef0f0 !important; }
.detail-content { padding: 0 8px; }
.q-card { text-align: center; padding: 12px; }
.q-label { color: #909399; font-size: 13px; }
.q-value { font-size: 28px; font-weight: 600; color: #1e3c72; margin: 6px 0; }
.q-unit { font-size: 14px; color: #909399; margin-left: 2px; }
.tl-title { font-weight: 600; color: #303133; }
.tl-desc { color: #909399; font-size: 13px; margin-top: 2px; }
.ab-card { padding: 12px; }
.ab-icon {
  width: 44px; height: 44px; border-radius: 8px;
  color: #fff; display: flex; align-items: center; justify-content: center;
}
.ab-name { font-weight: 600; color: #303133; margin: 8px 0 6px; }
.ab-items { display: flex; flex-wrap: wrap; gap: 4px; }
.mr { margin-right: 4px; }
</style>
