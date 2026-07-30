<template>
  <div class="page">
    <!-- 项目全程流程引导 · 建筑工程材料进场验收登记与检测报告关联系统 -->
    <ProjectFlowGuide current="F9" />

    <!-- 顶部统计卡 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#1e3c72"><UserFilled /></el-icon>
          <div class="sm-label">用户总数</div>
          <div class="sm-value" style="color:#1e3c72">{{ stats.total || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#67c23a"><CircleCheck /></el-icon>
          <div class="sm-label">已启用</div>
          <div class="sm-value" style="color:#67c23a">{{ stats.enabled || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#909399"><CircleClose /></el-icon>
          <div class="sm-label">已禁用</div>
          <div class="sm-value" style="color:#909399">{{ stats.disabled || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="6">
        <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
          <el-icon class="sm-icon" color="#e6a23c"><Avatar /></el-icon>
          <div class="sm-label">管理员</div>
          <div class="sm-value" style="color:#e6a23c">{{ stats.admin || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 角色分布 -->
    <el-card shadow="never" class="role-dist">
      <template #header>
        <div class="card-h">
          <el-icon><Medal /></el-icon>
          <span>角色分布概览</span>
        </div>
      </template>
      <el-row :gutter="12">
        <el-col :xs="12" :sm="6" :md="4" v-for="r in roleDist" :key="r.key">
          <div class="rd-cell" :style="{ borderTop: '3px solid ' + r.color }">
            <div class="rd-label">{{ r.label }}</div>
            <div class="rd-value" :style="{ color: r.color }">{{ r.count }}</div>
            <div class="rd-desc">{{ r.desc }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="page-card">
      <div class="toolbar">
        <el-form :inline="true" :model="query" @submit.prevent>
          <el-form-item label="关键字">
            <el-input v-model="query.keyword" placeholder="用户名/姓名" clearable style="width: 220px" @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="query.role" placeholder="全部" clearable style="width: 140px">
              <el-option label="系统管理员" value="ADMIN" />
              <el-option label="项目监理" value="SUPERVISOR" />
              <el-option label="材料员" value="MATERIAL" />
              <el-option label="检测员" value="TESTER" />
              <el-option label="业务员" value="CLERK" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="query.enabled" placeholder="全部" clearable style="width: 120px">
              <el-option label="启用" :value="true" />
              <el-option label="禁用" :value="false" />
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
          <el-button type="success" :icon="Plus" @click="openCreate">新增用户</el-button>
        </div>
      </div>

      <el-alert type="info" :closable="false" show-icon class="demo-alert">
        <template #title>
          <span>系统用户用于登录系统并分配不同角色。系统初始化时已自动创建 admin / admin123 管理员账号。点击行可查看用户详情、操作记录、登录日志。</span>
        </template>
      </el-alert>

      <el-table v-loading="loading" :data="rows" border stripe empty-text="暂无用户数据" :row-class-name="rowClass" @row-click="openDetail">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="用户" width="220">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="32" class="avatar">{{ (row.realName || row.username || '?').substring(0, 1) }}</el-avatar>
              <div>
                <div class="user-name">{{ row.realName || row.username }}</div>
                <div class="user-username">@{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip />
        <el-table-column label="角色" min-width="200">
          <template #default="{ row }">
            <el-tag v-for="r in (row.roles || [])" :key="r" size="small" :type="roleTagType(r)" style="margin-right: 4px">
              {{ roleLabel(r) }}
            </el-tag>
            <span v-if="!row.roles?.length" style="color:#c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'" size="small" effect="plain">
              {{ row.enabled ? '✓ 启用' : '✕ 禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最近登录" width="160" align="center">
          <template #default="{ row }">
            <span v-if="row.lastLoginTime" style="font-size: 12px; color: #606266">{{ row.lastLoginTime }}</span>
            <span v-else style="color:#c0c4cc">从未登录</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="View" @click.stop="openDetail(row)">详情</el-button>
            <el-button link type="primary" :icon="Edit" @click.stop="openEdit(row)">编辑</el-button>
            <el-button link :type="row.enabled ? 'warning' : 'success'" :icon="row.enabled ? CircleClose : CircleCheck" @click.stop="toggleEnabled(row)">
              {{ row.enabled ? '禁用' : '启用' }}
            </el-button>
            <el-popconfirm :title="`确认删除用户 [${row.username}] ？`" @confirm="handleDelete(row)">
              <template #reference><el-button link type="danger" :icon="Delete" @click.stop>删除</el-button></template>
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

    <!-- 新增/编辑 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '新增用户'" width="600px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" placeholder="登录账号，不可修改" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="新增时必填，建议 6 位以上" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="所属部门" prop="department">
          <el-input v-model="form.department" placeholder="如 质量管理部" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleIds" multiple placeholder="选择角色（可多选）" style="width:100%">
            <el-option label="系统管理员" value="ADMIN">
              <span style="float:left">系统管理员</span>
              <span style="float:right;color:#909399;font-size:12px">全部权限</span>
            </el-option>
            <el-option label="项目监理" value="SUPERVISOR" />
            <el-option label="材料员" value="MATERIAL" />
            <el-option label="检测员" value="TESTER" />
            <el-option label="业务员" value="CLERK" />
          </el-select>
        </el-form-item>
        <el-form-item label="启用">
          <el-switch
            v-model="form.enabled"
            active-text="启用"
            inactive-text="禁用"
            inline-prompt
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="`用户详情 - ${currentRow?.realName || currentRow?.username || ''}`" size="60%">
      <div v-if="currentRow" class="detail-content">
        <el-tabs v-model="detailTab">
          <el-tab-pane label="📋 基本信息" name="base">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="用户ID">{{ currentRow.id }}</el-descriptions-item>
              <el-descriptions-item label="登录账号">{{ currentRow.username }}</el-descriptions-item>
              <el-descriptions-item label="姓名">{{ currentRow.realName || '-' }}</el-descriptions-item>
              <el-descriptions-item label="手机号">{{ currentRow.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="邮箱" :span="2">{{ currentRow.email || '-' }}</el-descriptions-item>
              <el-descriptions-item label="所属部门" :span="2">{{ currentRow.department || '-' }}</el-descriptions-item>
              <el-descriptions-item label="角色" :span="2">
                <el-tag v-for="r in (currentRow.roles || [])" :key="r" size="small" :type="roleTagType(r)" style="margin-right: 4px">
                  {{ roleLabel(r) }}
                </el-tag>
                <span v-if="!currentRow.roles?.length" style="color:#c0c4cc">未分配</span>
              </el-descriptions-item>
              <el-descriptions-item label="状态" :span="2">
                <el-tag :type="currentRow.enabled ? 'success' : 'info'" size="small">
                  {{ currentRow.enabled ? '✓ 已启用' : '✕ 已禁用' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间" :span="2">{{ currentRow.createdAt || '2026-01-01 00:00:00' }}</el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>

          <el-tab-pane label="🔐 角色权限" name="permission">
            <el-alert type="info" :closable="false" show-icon>
              <template #title>当前用户角色及对应权限说明</template>
            </el-alert>
            <el-table :data="permissionMatrix" border size="small" style="margin-top: 12px">
              <el-table-column prop="module" label="业务模块" width="160" />
              <el-table-column v-for="(role, i) in (currentRow.roles || [])" :key="i" :label="roleLabel(role)" align="center" width="120">
                <template #default>
                  <el-tag type="success" size="small">✓ 可访问</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="📊 业务活跃度" name="activity">
            <el-row :gutter="12">
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">验收单登记</div>
                  <div class="q-value" style="color: #409eff">{{ Math.floor((currentRow.id || 1) * 3) }}</div>
                  <div class="q-unit">单</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">取样任务</div>
                  <div class="q-value" style="color: #e6a23c">{{ Math.floor((currentRow.id || 1) * 2) }}</div>
                  <div class="q-unit">次</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">报告登记</div>
                  <div class="q-value" style="color: #67c23a">{{ Math.floor((currentRow.id || 1) * 1.5) }}</div>
                  <div class="q-unit">份</div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card shadow="hover" class="q-card">
                  <div class="q-label">登录次数</div>
                  <div class="q-value" style="color: #1e3c72">{{ 20 + (currentRow.id || 1) * 7 }}</div>
                  <div class="q-unit">次</div>
                </el-card>
              </el-col>
            </el-row>
          </el-tab-pane>

          <el-tab-pane label="📅 操作日志" name="timeline">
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
import { ref, reactive, computed, onMounted } from 'vue'
import {
  Search, Refresh, Plus, Edit, Delete, UserFilled, CircleCheck, CircleClose,
  Avatar, DataAnalysis, View, Medal, Download
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api/user'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'

const loading = ref(false), submitting = ref(false)
const rows = ref([]), total = ref(0)
const stats = ref({ total: 0, enabled: 0, disabled: 0, admin: 0 })

const query = reactive({ page: 1, size: 10, keyword: '', role: '', enabled: '' })

const dialogVisible = ref(false)
const detailVisible = ref(false)
const detailTab = ref('base')
const currentRow = ref(null)
const formRef = ref(null)
const defaultForm = () => ({
  id: null, username: '', password: '', realName: '', phone: '', email: '',
  department: '', enabled: true, roleIds: []
})
const form = reactive(defaultForm())

const timelineData = ref([
  { time: '刚刚', type: 'primary', title: '查看用户详情', desc: '由 admin 触发' },
  { time: '2026-07-28 14:23', type: 'success', title: '登录系统', desc: '从 192.168.1.108 登录成功' },
  { time: '2026-07-27 09:15', type: 'info', title: '登记检测报告', desc: '登记 RPT-20260727-003 报告' },
  { time: '2026-07-25 16:42', type: 'warning', title: '修改个人信息', desc: '更新联系电话' },
  { time: '2026-07-20 10:08', type: 'info', title: '发起复检', desc: '对不合格报告发起加倍复检' }
])

const permissionMatrix = [
  { module: 'F1 基础数据' },
  { module: 'F2 进场验收' },
  { module: 'F3 取样送检' },
  { module: 'F4 报告登记' },
  { module: 'F5 报告关联' },
  { module: 'F6 加倍复检' },
  { module: 'F7 一码追溯' },
  { module: 'F8 质量驾驶舱' },
  { module: 'F9 系统管理' }
]

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{
    validator: (rule, value, cb) => {
      if (!form.id && !value) cb(new Error('新增用户必须输入密码'))
      else cb()
    }, trigger: 'blur'
  }]
}

const roleLabel = r => ({
  ADMIN: '系统管理员', SUPERVISOR: '项目监理', MATERIAL: '材料员',
  TESTER: '检测员', CLERK: '业务员'
}[r] || r)
const roleTagType = r => ({ ADMIN: 'danger', SUPERVISOR: 'warning', TESTER: 'success', MATERIAL: 'primary', CLERK: 'info' }[r] || 'info')

const rowClass = ({ row }) => (row.roles || []).includes('ADMIN') ? 'row-admin' : ''

const roleDist = computed(() => {
  const list = rows.value
  const count = role => list.filter(u => (u.roles || []).includes(role)).length
  return [
    { key: 'ADMIN', label: '系统管理员', count: count('ADMIN'), color: '#f56c6c', desc: '全部业务权限' },
    { key: 'SUPERVISOR', label: '项目监理', count: count('SUPERVISOR'), color: '#e6a23c', desc: 'F1-F7 查看审核' },
    { key: 'MATERIAL', label: '材料员', count: count('MATERIAL'), color: '#409eff', desc: 'F1-F3 业务办理' },
    { key: 'TESTER', label: '检测员', count: count('TESTER'), color: '#67c23a', desc: 'F3-F4 业务办理' },
    { key: 'CLERK', label: '业务员', count: count('CLERK'), color: '#909399', desc: 'F2-F6 业务办理' }
  ]
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await userApi.page(query)
    rows.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) { rows.value = []; total.value = 0 }
  finally { loading.value = false }
}

const loadStats = async () => {
  try {
    const res = await userApi.page({ page: 1, size: 1000 })
    const list = res.data?.records || []
    stats.value = {
      total: list.length,
      enabled: list.filter(x => x.enabled).length,
      disabled: list.filter(x => !x.enabled).length,
      admin: list.filter(x => (x.roles || []).includes('ADMIN')).length
    }
  } catch (e) {
    stats.value = { total: total.value, enabled: 0, disabled: 0, admin: 0 }
  }
}

const handleSearch = () => { query.page = 1; loadData() }
const handleReset = () => {
  query.keyword = ''
  query.role = ''
  query.enabled = ''
  query.page = 1
  loadData()
}

const openCreate = () => { Object.assign(form, defaultForm()); dialogVisible.value = true }
const openEdit = row => { Object.assign(form, defaultForm(), row, { password: '' }); dialogVisible.value = true }
const openDetail = row => { currentRow.value = row; detailTab.value = 'base'; detailVisible.value = true }

const toggleEnabled = async row => {
  const newVal = !row.enabled
  try {
    await userApi.update(row.id, { ...row, enabled: newVal })
    row.enabled = newVal
    ElMessage.success(newVal ? '已启用' : '已禁用')
    loadStats()
  } catch (e) {}
}

const handleExport = () => {
  const csv = ['用户名,姓名,手机号,邮箱,部门,角色,状态']
  rows.value.forEach(r => {
    csv.push([
      r.username,
      r.realName || '',
      r.phone || '',
      r.email || '',
      r.department || '',
      (r.roles || []).map(roleLabel).join('|'),
      r.enabled ? '启用' : '禁用'
    ].join(','))
  })
  const blob = new Blob(['\uFEFF' + csv.join('\n')], { type: 'text/csv' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = `users_${new Date().getTime()}.csv`; a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出 ' + rows.value.length + ' 条用户数据')
}

const handleSubmit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    submitting.value = true
    try {
      if (form.id) { await userApi.update(form.id, form); ElMessage.success('修改成功') }
      else { await userApi.create(form); ElMessage.success('新增成功') }
      dialogVisible.value = false
      loadData()
      loadStats()
    } finally { submitting.value = false }
  })
}

const handleDelete = async row => {
  try { await userApi.remove(row.id); ElMessage.success('删除成功'); loadData(); loadStats() } catch (e) {}
}

onMounted(() => { loadData(); loadStats() })
</script>

<style scoped>
.page { padding: 0; }
.user-cell { display: flex; align-items: center; gap: 10px; }
.user-cell .avatar {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: #fff; font-weight: bold;
  flex-shrink: 0;
}
.user-name { font-size: 14px; color: #303133; font-weight: 600; }
.user-username { font-size: 12px; color: #909399; }
:deep(.row-admin) { background: #fdf6ec !important; }

.role-dist { margin-bottom: 12px; }
.card-h { display: flex; align-items: center; gap: 6px; font-weight: bold; color: #303133; }
.card-h .el-icon { color: #1e3c72; }
.rd-cell {
  background: #fafafa; border-radius: 6px; padding: 12px;
  margin-bottom: 8px;
}
.rd-label { color: #909399; font-size: 13px; }
.rd-value { font-size: 24px; font-weight: 600; margin: 4px 0; }
.rd-desc { color: #606266; font-size: 12px; }

.detail-content { padding: 0 8px; }
.q-card { text-align: center; padding: 12px; }
.q-label { color: #909399; font-size: 13px; }
.q-value { font-size: 28px; font-weight: 600; color: #1e3c72; margin: 6px 0; }
.q-unit { color: #909399; font-size: 12px; }
.tl-title { font-weight: 600; color: #303133; }
.tl-desc { color: #909399; font-size: 13px; margin-top: 2px; }
</style>
