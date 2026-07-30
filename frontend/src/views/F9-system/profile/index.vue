<template>
  <div class="page profile-page">
    <!-- 顶部欢迎 -->
    <el-card shadow="never" class="welcome-card">
      <div class="welcome-row">
        <el-avatar :size="64" class="big-avatar">
          {{ (profile.realName || profile.username || '?').substring(0, 1) }}
        </el-avatar>
        <div class="welcome-text">
          <h2>{{ profile.realName || profile.username || '系统用户' }}</h2>
          <div class="meta">
            <el-tag v-for="r in profile.roles || []" :key="r" effect="plain" type="info" size="small" class="mr">
              {{ roleLabel(r) }}
            </el-tag>
            <el-tag v-if="!profile.roles?.length" effect="plain" type="info" size="small">系统管理员</el-tag>
          </div>
          <div class="hint">@{{ profile.username || '-' }} · 用户 ID：{{ profile.id || '-' }}</div>
        </div>
        <div class="welcome-action">
          <el-button type="primary" :icon="Lock" @click="pwdDialog = true">修改密码</el-button>
        </div>
      </div>
    </el-card>

    <el-row :gutter="16" style="margin-top: 16px">
      <!-- 基础信息 -->
      <el-col :xs="24" :md="14">
        <el-card shadow="hover" class="block-card">
          <template #header>
            <div class="card-h">
              <el-icon><User /></el-icon>
              <span>📋 基础信息</span>
            </div>
          </template>
          <el-descriptions :column="2" border size="default">
            <el-descriptions-item label="用户ID">{{ profile.id || '-' }}</el-descriptions-item>
            <el-descriptions-item label="登录账号">{{ profile.username || '-' }}</el-descriptions-item>
            <el-descriptions-item label="真实姓名">{{ profile.realName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="角色">
              <el-tag v-for="r in profile.roles || []" :key="r" effect="plain" type="info" size="small" class="mr">
                {{ roleLabel(r) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="账号状态">
              <el-tag type="success" effect="plain" size="small">● 正常</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="登录方式">JWT Token</el-descriptions-item>
            <el-descriptions-item label="所属模块">建筑工程材料进场验收登记与检测报告关联系统</el-descriptions-item>
            <el-descriptions-item label="Token 有效期">24 小时</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 安全中心 -->
      <el-col :xs="24" :md="10">
        <el-card shadow="hover" class="block-card">
          <template #header>
            <div class="card-h">
              <el-icon><Key /></el-icon>
              <span>🔐 安全中心</span>
            </div>
          </template>
          <div class="security-item">
            <div class="si-info">
              <div class="si-title">登录密码</div>
              <div class="si-desc">建议每 90 天更换一次，密码长度 ≥ 6 位</div>
            </div>
            <el-button :icon="Lock" @click="pwdDialog = true">修改</el-button>
          </div>
          <el-divider />
          <div class="security-item">
            <div class="si-info">
              <div class="si-title">本地缓存</div>
              <div class="si-desc">清空浏览器本地存储的 Token 与用户信息</div>
            </div>
            <el-button :icon="Delete" @click="clearLocal">清空</el-button>
          </div>
          <el-divider />
          <div class="security-item">
            <div class="si-info">
              <div class="si-title">登录会话</div>
              <div class="si-desc">退出当前账号，返回登录页</div>
            </div>
            <el-button type="danger" :icon="SwitchButton" @click="logoutNow">退出</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 操作日志 -->
    <el-card shadow="hover" class="block-card" style="margin-top: 16px">
      <template #header>
        <div class="card-h">
          <el-icon><Document /></el-icon>
          <span>📝 我的最近操作</span>
          <el-tag type="info" effect="plain" size="small" style="margin-left:auto">演示数据</el-tag>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item v-for="(a, i) in activityLogs" :key="i" :timestamp="a.time" :type="a.type" :hollow="i !== activityLogs.length - 1">
          <div class="log-title">{{ a.title }}</div>
          <div class="log-desc">{{ a.desc }}</div>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="pwdDialog" title="🔐 修改密码" width="460px" :close-on-click-modal="false" @closed="resetPwdForm">
      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px">
        <template #title>密码长度 ≥ 6 位，修改后下次登录生效</template>
      </el-alert>
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="84px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password clearable />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password clearable />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password clearable />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdDialog = false">取消</el-button>
        <el-button type="primary" :loading="pwdLoading" @click="submitPwd">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  User, Key, Lock, Delete, SwitchButton, Document
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { profileApi } from '@/api/user'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const profile = reactive({
  id: null,
  username: '',
  realName: '',
  roles: []
})

const roleLabelMap = {
  ADMIN: '系统管理员',
  SUPERVISOR: '项目监理',
  MATERIAL: '材料员',
  TESTER: '检测员',
  CLERK: '业务员'
}
const roleLabel = r => roleLabelMap[r] || r

const loadProfile = async () => {
  try {
    const res = await profileApi.me()
    Object.assign(profile, res.data || {})
  } catch (e) {
    // 兜底用 store
    Object.assign(profile, userStore.userInfo || {})
  }
}

const activityLogs = ref([
  { time: '刚刚', type: 'primary', title: '登录系统', desc: '通过账号密码登录管理后台' },
  { time: '2026-07-27 14:00', type: 'success', title: '查看仪表盘', desc: '查看当日质量数据驾驶舱' },
  { time: '2026-07-27 13:55', type: 'warning', title: '追溯报告 RPT-20260430-0001', desc: '查询不合格报告复检闭环' },
  { time: '2026-07-27 13:50', type: 'info', title: '审核验收单 ACT-20260615-001', desc: '完成 1 张验收单的审核' }
])

// 修改密码
const pwdDialog = ref(false)
const pwdLoading = ref(false)
const pwdFormRef = ref(null)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, cb) => {
        if (value !== pwdForm.newPassword) cb(new Error('两次输入的密码不一致'))
        else cb()
      },
      trigger: 'blur'
    }
  ]
}

const resetPwdForm = () => {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
  pwdFormRef.value?.clearValidate()
}

const submitPwd = () => {
  pwdFormRef.value.validate(async valid => {
    if (!valid) return
    pwdLoading.value = true
    try {
      await profileApi.changePassword({
        oldPassword: pwdForm.oldPassword,
        newPassword: pwdForm.newPassword
      })
      ElMessage.success('密码修改成功，请重新登录')
      pwdDialog.value = false
      setTimeout(() => userStore.logout(), 800)
    } catch (e) {
      // 错误已由全局拦截器提示
    } finally {
      pwdLoading.value = false
    }
  })
}

const clearLocal = () => {
  ElMessageBox.confirm('确定清空本地缓存并重新加载吗？', '清空缓存', { type: 'warning' })
    .then(() => {
      localStorage.clear()
      sessionStorage.clear()
      window.location.reload()
    })
    .catch(() => null)
}

const logoutNow = () => {
  ElMessageBox.confirm('确定退出当前账号吗？', '提示', { type: 'warning' })
    .then(() => userStore.logout())
    .catch(() => null)
}

onMounted(loadProfile)
</script>

<style scoped>
.profile-page { padding: 0; }
.welcome-card { border: none; }
.welcome-row { display: flex; align-items: center; gap: 18px; }
.welcome-row .big-avatar {
  background: linear-gradient(135deg, #1e3c72, #2a5298);
  color: #fff; font-size: 28px; font-weight: 600;
}
.welcome-text { flex: 1; }
.welcome-text h2 { margin: 0 0 6px 0; font-size: 20px; color: #303133; }
.welcome-text .meta { margin-bottom: 4px; }
.welcome-text .hint { color: #909399; font-size: 13px; }
.welcome-action { flex-shrink: 0; }

.block-card { border-radius: 8px; }
.card-h { display: flex; align-items: center; gap: 6px; font-weight: 600; }
.card-h .el-icon { color: #1e3c72; }

.security-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 4px 0;
}
.si-info .si-title { font-weight: 600; color: #303133; }
.si-info .si-desc { color: #909399; font-size: 13px; margin-top: 2px; }

.log-title { font-weight: 600; color: #303133; }
.log-desc { color: #909399; font-size: 13px; margin-top: 2px; }

:deep(.el-descriptions__label) { color: #606266; font-weight: 500; }
.mr { margin-right: 6px; }
</style>
