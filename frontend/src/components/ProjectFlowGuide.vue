<template>
  <!-- 建筑工程材料进场验收登记与检测报告关联系统 · 项目全程流程 -->
  <div class="flow-guide" v-if="visible">
    <el-card shadow="never" class="flow-card">
      <div class="flow-head">
        <div class="flow-title">
          <el-icon :size="18" color="#1e3c72"><Connection /></el-icon>
          <span>项目全程流程 · 建筑工程材料进场验收登记与检测报告关联系统</span>
        </div>
        <el-button link type="info" :icon="visible ? ArrowUp : ArrowDown" @click="$emit('toggle')">
          {{ visible ? '收起' : '展开' }}
        </el-button>
      </div>
      <el-steps :active="activeIndex" align-center finish-status="success" class="flow-step">
        <el-step v-for="(s, i) in steps" :key="i" :title="s.title" :description="s.desc" :icon="s.icon" :status="statusOf(i)" />
      </el-steps>
      <div class="flow-tip">
        <el-alert :type="tipType" :closable="false" show-icon>
          <template #title>{{ tipText }}</template>
        </el-alert>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Connection, OfficeBuilding, DocumentChecked, Promotion, Medal, View, Warning, CircleCheck, ArrowUp, ArrowDown
} from '@element-plus/icons-vue'

const props = defineProps({
  current: { type: String, default: '' },     // 当前阶段 key
  visible: { type: Boolean, default: true }
})
defineEmits(['toggle'])
const route = useRoute()
const router = useRouter()

// 项目全程：从 F1 到 F9 完整闭环
const steps = [
  { key: 'F1', title: 'F1 基础数据', desc: '项目/供应商/材料/检测机构', icon: OfficeBuilding },
  { key: 'F2', title: 'F2 进场验收', desc: '登记验收单并审核', icon: DocumentChecked },
  { key: 'F3', title: 'F3 取样送检', desc: '封样 · 送检 · 接收', icon: Promotion },
  { key: 'F4', title: 'F4 报告登记', desc: '录入检测报告', icon: Medal },
  { key: 'F5', title: 'F5 报告关联', desc: '主/补充/复检关联', icon: Connection },
  { key: 'F6', title: 'F6 加倍复检', desc: '不合格报告复检闭环', icon: Warning },
  { key: 'F7', title: 'F7 一码追溯', desc: '全生命周期追溯', icon: View },
  { key: 'F8', title: 'F8 质量驾驶舱', desc: '统计分析与导出', icon: CircleCheck }
]

// 优先用 props.current，其次用 route.path
const activeIndex = computed(() => {
  const key = props.current || stepKeyFromPath(route.path)
  const idx = steps.findIndex(s => s.key === key)
  return idx >= 0 ? idx : 0
})

function stepKeyFromPath(p) {
  if (!p) return ''
  if (p.startsWith('/basic')) return 'F1'
  if (p.startsWith('/acceptance')) return 'F2'
  if (p.startsWith('/sampling')) return 'F3'
  if (p.startsWith('/report')) return 'F4'
  if (p.startsWith('/report-links')) return 'F5'
  if (p.startsWith('/recheck')) return 'F6'
  if (p.startsWith('/trace')) return 'F7'
  if (p.startsWith('/statistics')) return 'F8'
  if (p.startsWith('/user')) return 'F9'
  return ''
}

function statusOf(i) {
  const cur = activeIndex.value
  if (i < cur) return 'finish'
  if (i === cur) return 'process'
  return 'wait'
}

const tipMap = {
  F1: { type: 'info', text: '当前阶段：F1 基础数据。请先在"项目 / 供应商 / 材料 / 检测机构"中维护业务档案，作为后续 F2-F8 的数据归属。' },
  F2: { type: 'primary', text: '当前阶段：F2 进场验收。从 F1 关联项目与供应商，新建包含材料明细的验收单 → 审核通过后即可进入 F3。' },
  F3: { type: 'warning', text: '当前阶段：F3 取样送检。从已通过验收单自动生成关键材料取样任务 → 取样封样 → 选检测机构送检 → 实验室接收。' },
  F4: { type: 'success', text: '当前阶段：F4 报告登记。F3 任务被实验室接收后即可登记检测报告，录入结论/检验员/批准人等。' },
  F5: { type: 'primary', text: '当前阶段：F5 报告关联。建立主报告/补充报告/抽检关联，支持一码反查验收单与取样任务。' },
  F6: { type: 'danger', text: '当前阶段：F6 加倍复检。针对 F4 不合格报告发起加倍取样复检，合格关闭或不合格退场。' },
  F7: { type: 'info', text: '当前阶段：F7 一码追溯。支持按验收单号 / 封样编号 / 报告编号 / 任务单号 全生命周期反查。' },
  F8: { type: 'success', text: '当前阶段：F8 质量驾驶舱。多维统计与图表展示，辅助管理层决策。' },
  F9: { type: 'info', text: '当前阶段：F9 系统管理。账号、角色与个人中心。' }
}

const tipType = computed(() => (tipMap[steps[activeIndex.value]?.key]?.type || 'info'))
const tipText = computed(() => (tipMap[steps[activeIndex.value]?.key]?.text || ''))
</script>

<style scoped>
.flow-guide { margin-bottom: 12px; }
.flow-card { border-radius: 8px; }
.flow-head {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 4px;
}
.flow-title { display: flex; align-items: center; gap: 6px; font-weight: bold; color: #1e3c72; }
.flow-step { margin: 4px 0 8px; }
.flow-tip { margin-top: 6px; }
</style>
