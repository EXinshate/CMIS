<template>
  <div class="page trace-page">
    <!-- 项目全程流程引导 · 建筑工程材料进场验收登记与检测报告关联系统 -->
    <ProjectFlowGuide current="F7" />

    <el-card class="page-card">
      <template #header>
        <div class="card-h">
          <el-icon><Search /></el-icon>
          <span>全生命周期一码追溯</span>
          <el-tag type="info" effect="plain" size="small">支持：验收单号 / 封样编号 / 报告编号 / 任务单号</el-tag>
        </div>
      </template>

      <div class="search-bar">
        <el-input
          v-model="keyword"
          placeholder="输入验收单号 / 封样编号 / 报告编号 / 任务单号 任一关键字进行全链路追溯"
          size="large"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" size="large" :loading="loading" :icon="Search" @click="handleSearch">
          追溯
        </el-button>
        <el-button size="large" :icon="RefreshLeft" @click="reset">重置</el-button>
      </div>

      <div class="quick-keys">
        <span class="qk-label">快捷示例：</span>
        <el-tag
          v-for="(item, i) in quickKeys"
          :key="i"
          :type="item.type"
          class="qk-item"
          effect="plain"
          @click="fillKeyword(item.kw)"
        >
          <el-icon><DocumentChecked v-if="i === 0" /><List v-else-if="i === 1" /><Files v-else-if="i === 2" /><Postcard v-else /></el-icon>
          {{ item.label }}：{{ item.kw }}
        </el-tag>
      </div>

      <el-alert
        v-if="trace"
        :title="`最终质量结论：${finalQualityLabel(trace.finalQualityStatus)}`"
        :type="finalQualityType(trace.finalQualityStatus)"
        :closable="false"
        show-icon
        style="margin: 16px 0"
      />

      <el-skeleton v-else-if="loading" :rows="3" animated style="margin: 16px 0" />

      <el-empty
        v-else-if="!loading && searched && !trace"
        description="未找到相关追溯数据，请确认关键字是否正确"
        :image-size="120"
        style="margin: 32px 0"
      />

      <el-empty
        v-else-if="!loading && !searched"
        description="请输入关键字或选择上方快捷示例开始追溯"
        :image-size="140"
        style="margin: 32px 0"
      />
    </el-card>

    <template v-if="trace">
      <!-- 概览小卡 -->
      <el-row :gutter="12" style="margin-top: 12px">
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
            <el-icon class="sm-icon" color="#1e3c72"><DocumentChecked /></el-icon>
            <div class="sm-label">关联验收单</div>
            <div class="sm-value" style="color:#1e3c72">{{ trace.acceptanceInfo ? 1 : 0 }}</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
            <el-icon class="sm-icon" color="#409eff"><List /></el-icon>
            <div class="sm-label">关联取样任务</div>
            <div class="sm-value" style="color:#409eff">{{ trace.samplingInfo ? 1 : 0 }}</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
            <el-icon class="sm-icon" color="#67c23a"><Files /></el-icon>
            <div class="sm-label">关联报告</div>
            <div class="sm-value" style="color:#67c23a">{{ trace.reportInfo ? 1 : 0 }}</div>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover" class="stat-mini" :body-style="{ padding: '14px' }">
            <el-icon class="sm-icon" color="#e6a23c"><Connection /></el-icon>
            <div class="sm-label">报告关联条数</div>
            <div class="sm-value" style="color:#e6a23c">{{ (trace.reportLinks || []).length }}</div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="16" style="margin-top: 16px">
        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>
              <div class="card-h"><el-icon><DocumentChecked /></el-icon><span>F2 进场验收</span></div>
            </template>
            <template v-if="trace.acceptanceInfo">
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="验收单号">{{ trace.acceptanceInfo.orderNo }}</el-descriptions-item>
                <el-descriptions-item label="验收日期">{{ trace.acceptanceInfo.acceptanceDate }}</el-descriptions-item>
                <el-descriptions-item :span="2" label="工程项目">{{ trace.acceptanceInfo.projectName }}</el-descriptions-item>
                <el-descriptions-item :span="2" label="供应商">{{ trace.acceptanceInfo.supplierName }}</el-descriptions-item>
                <el-descriptions-item label="登记人">{{ trace.acceptanceInfo.inspectorName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="accStatusType(trace.acceptanceInfo.status)" size="small">{{ accStatusLabel(trace.acceptanceInfo.status) }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item :span="2" label="备注">{{ trace.acceptanceInfo.remark || '-' }}</el-descriptions-item>
              </el-descriptions>
            </template>
            <el-empty v-else description="无关联进场验收单" :image-size="80" />
          </el-card>
        </el-col>

        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>
              <div class="card-h"><el-icon><List /></el-icon><span>F3 取样送检</span></div>
            </template>
            <template v-if="trace.samplingInfo">
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="任务单号">{{ trace.samplingInfo.taskNo }}</el-descriptions-item>
                <el-descriptions-item label="取样日期">{{ trace.samplingInfo.samplingDate || '-' }}</el-descriptions-item>
                <el-descriptions-item label="材料">{{ trace.samplingInfo.materialName }}</el-descriptions-item>
                <el-descriptions-item label="规格">{{ trace.samplingInfo.specification || '-' }}</el-descriptions-item>
                <el-descriptions-item label="批号">{{ trace.samplingInfo.batchNo || '-' }}</el-descriptions-item>
                <el-descriptions-item label="封样编号">{{ trace.samplingInfo.sealNo || '-' }}</el-descriptions-item>
                <el-descriptions-item label="检测机构">{{ trace.samplingInfo.labName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="smpStatusType(trace.samplingInfo.status)" size="small">{{ smpStatusLabel(trace.samplingInfo.status) }}</el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </template>
            <el-empty v-else description="无关联取样任务" :image-size="80" />
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="16" style="margin-top: 16px">
        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>
              <div class="card-h"><el-icon><Files /></el-icon><span>F4 检测报告</span></div>
            </template>
            <template v-if="trace.reportInfo">
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="报告编号">{{ trace.reportInfo.reportNo }}</el-descriptions-item>
                <el-descriptions-item label="报告日期">{{ trace.reportInfo.reportDate }}</el-descriptions-item>
                <el-descriptions-item label="检测结论">
                  <el-tag :type="conclType(trace.reportInfo.conclusion)" size="small">{{ conclLabel(trace.reportInfo.conclusion) }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="检验员">{{ trace.reportInfo.testerName || '-' }}</el-descriptions-item>
                <el-descriptions-item :span="2" label="检测机构">{{ trace.reportInfo.labName || '-' }}</el-descriptions-item>
                <el-descriptions-item :span="2" label="备注">{{ trace.reportInfo.remark || '-' }}</el-descriptions-item>
              </el-descriptions>
            </template>
            <el-empty v-else description="无关联检测报告" :image-size="80" />
          </el-card>
        </el-col>

        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>
              <div class="card-h"><el-icon><Warning /></el-icon><span>F6 加倍复检</span></div>
            </template>
            <template v-if="trace.recheckInfo">
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="复检单号">{{ trace.recheckInfo.recheckNo }}</el-descriptions-item>
                <el-descriptions-item label="复检状态">
                  <el-tag :type="rckStatusType(trace.recheckInfo.status)" size="small">{{ rckStatusLabel(trace.recheckInfo.status) }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="复检机构">{{ trace.recheckInfo.recheckLabName || '-' }}</el-descriptions-item>
                <el-descriptions-item label="复检报告号">{{ trace.recheckInfo.recheckReportNo || '-' }}</el-descriptions-item>
                <el-descriptions-item :span="2" label="复检结果">{{ trace.recheckInfo.recheckResult || '-' }}</el-descriptions-item>
                <el-descriptions-item :span="2" label="处置意见">{{ trace.recheckInfo.disposalOpinion || '-' }}</el-descriptions-item>
              </el-descriptions>
            </template>
            <el-empty v-else description="无加倍复检" :image-size="80" />
          </el-card>
        </el-col>
      </el-row>

      <el-card shadow="hover" style="margin-top: 16px">
        <template #header>
          <div class="card-h">
            <el-icon><Connection /></el-icon>
            <span>F5 多维报告关联</span>
            <el-tag type="info" size="small" effect="plain">{{ (trace.reportLinks || []).length }} 条</el-tag>
          </div>
        </template>
        <el-table v-if="(trace.reportLinks || []).length" :data="trace.reportLinks" border size="small">
          <el-table-column prop="reportNo" label="报告编号" width="180" />
          <el-table-column label="关联类型" width="120" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="linkTypeTag(row.linkType)">
                {{ linkTypeLabel(row.linkType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="acceptanceOrderNo" label="验收单号" width="180" />
          <el-table-column prop="samplingTaskNo" label="任务单号" width="180" />
          <el-table-column prop="operatorName" label="操作人" width="100" align="center" />
          <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
        </el-table>
        <el-empty v-else description="无关联记录" :image-size="60" />
      </el-card>

      <el-card shadow="hover" style="margin-top: 16px">
        <template #header>
          <div class="card-h"><el-icon><Clock /></el-icon><span>全生命周期时间轴</span></div>
        </template>
        <el-timeline v-if="(trace.timeline || []).length">
          <el-timeline-item
            v-for="(t, i) in trace.timeline"
            :key="i"
            :timestamp="t.time || t.timestamp || ''"
            :type="t.type || 'primary'"
            :hollow="i !== (trace.timeline.length - 1)"
            placement="top"
          >
            <h4 style="margin: 0">{{ t.title || t.event || t.node }}</h4>
            <p v-if="t.description || t.desc" style="margin: 4px 0; color: #606266">{{ t.description || t.desc }}</p>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无时间轴数据" :image-size="60" />
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import {
  Search, DocumentChecked, List, Files, Warning, Connection, Clock,
  Postcard, RefreshLeft
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { traceApi } from '@/api/trace'
import ProjectFlowGuide from '@/components/ProjectFlowGuide.vue'

const keyword = ref('')
const trace = ref(null)
const loading = ref(false)
const searched = ref(false)

const quickKeys = [
  { kw: 'ACT-20260315-001', label: '验收单', type: 'primary' },
  { kw: 'SMP-20260320-0001', label: '任务单', type: 'warning' },
  { kw: 'RPT-20260328-0001', label: '报告', type: 'success' },
  { kw: 'SEAL-2026-0320-0001', label: '封样', type: 'info' },
  { kw: 'RPT-20260430-0001', label: '不合格复检', type: 'danger' }
]

const fillKeyword = kw => {
  keyword.value = kw
  handleSearch()
}

const handleSearch = async () => {
  if (!keyword.value?.trim()) { ElMessage.warning('请输入追溯关键字'); return }
  loading.value = true
  searched.value = true
  try {
    const res = await traceApi.search(keyword.value.trim())
    trace.value = res.data || null
  } catch (e) {
    trace.value = null
  } finally { loading.value = false }
}

const reset = () => {
  keyword.value = ''
  trace.value = null
  searched.value = false
}

// 状态映射
const accStatusType = s => ({ PENDING_AUDIT: 'warning', PASSED: 'success', REJECTED: 'danger' }[s] || 'info')
const accStatusLabel = s => ({ PENDING_AUDIT: '待审核', PASSED: '已通过', REJECTED: '已退回' }[s] || s || '-')
const smpStatusType = s => ({ PENDING_SAMPLE: 'warning', SAMPLED: 'primary', SENT: 'info', LAB_RECEIVED: 'success' }[s] || 'info')
const smpStatusLabel = s => ({ PENDING_SAMPLE: '待取样', SAMPLED: '已取样', SENT: '已送检', LAB_RECEIVED: '已接收' }[s] || s || '-')
const conclType = c => ({ QUALIFIED: 'success', UNQUALIFIED: 'danger', PENDING: 'info' }[c] || 'info')
const conclLabel = c => ({ QUALIFIED: '合格', UNQUALIFIED: '不合格', PENDING: '检测中' }[c] || c || '-')
const rckStatusType = s => ({ PENDING_RECHECK: 'danger', DOUBLE_SAMPLED: 'warning', SENT_RECHECK: 'info', CLOSED_PASSED: 'success', CLOSED_REJECTED: 'danger' }[s] || 'info')
const rckStatusLabel = s => ({ PENDING_RECHECK: '待发起', DOUBLE_SAMPLED: '已加倍取样', SENT_RECHECK: '已送复检', CLOSED_PASSED: '复检合格', CLOSED_REJECTED: '复检不合格' }[s] || s || '-')

const finalQualityType = s => ({ QUALIFIED: 'success', UNQUALIFIED: 'danger', IN_PROGRESS: 'info' }[s] || 'info')
const finalQualityLabel = s => ({ QUALIFIED: '合格准予使用', UNQUALIFIED: '不合格责令退场', IN_PROGRESS: '检测流转中' }[s] || s || '未知')

const linkTypeLabel = lt => ({ PRIMARY: '主报告', SUPPLEMENTARY: '补充', RECHECK: '复检', SAMPLING_BIND: '抽检关联' }[lt] || lt)
const linkTypeTag = lt => ({ PRIMARY: 'success', SUPPLEMENTARY: 'warning', RECHECK: 'danger', SAMPLING_BIND: 'info' }[lt] || 'info')
</script>

<style scoped>
.trace-page { padding: 0; }
.search-bar { display: flex; gap: 12px; }
.search-bar .el-input { flex: 1; }
.card-h { display: flex; align-items: center; gap: 6px; font-weight: bold; }
.quick-keys {
  display: flex; align-items: center; gap: 8px; flex-wrap: wrap;
  margin-top: 12px; padding: 8px 12px;
  background: #fafafa; border-radius: 6px;
}
.qk-label { color: #909399; font-size: 12px; }
.qk-item { cursor: pointer; }
.qk-item :deep(.el-icon) { margin-right: 2px; }
</style>
