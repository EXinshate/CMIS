<template>
  <div class="login-container">
    <!-- 左侧品牌信息 -->
    <div class="login-left">
      <div class="brand">
        <div class="brand-logo">
          <el-icon :size="42"><Tools /></el-icon>
        </div>
        <h1>建筑工程材料进场验收登记与检测报告关联系统</h1>
        <p class="brand-sub">Construction Material Acceptance &amp; Inspection Report Correlation System</p>
        <ul class="brand-features">
          <li><el-icon><CircleCheck /></el-icon> 进场验收 · 流程闭环</li>
          <li><el-icon><CircleCheck /></el-icon> 取样送检 · 一码追溯</li>
          <li><el-icon><CircleCheck /></el-icon> 报告多维关联 · 复检预警</li>
          <li><el-icon><CircleCheck /></el-icon> 质量数据驾驶舱 · 实时统计</li>
        </ul>
      </div>
    </div>

    <!-- 右侧登录卡片 -->
    <div class="login-right">
      <el-card class="login-card" shadow="always">
        <div class="login-head">
          <h2>欢迎登录</h2>
          <p>请使用您的账号进入系统</p>
        </div>

        <el-form
          ref="formRef"
          :model="loginForm"
          :rules="rules"
          size="large"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              class="login-button"
              :loading="loading"
              @click="handleLogin"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>

        <el-divider><span class="divider-text">演示账号一键填充</span></el-divider>

        <div class="quick-accounts">
          <el-tag
            v-for="acc in demoAccounts"
            :key="acc.user"
            :type="acc.type"
            class="account-tag"
            effect="plain"
            @click="fillAccount(acc)"
          >
            <el-icon><Avatar /></el-icon>
            <span class="acc-user">{{ acc.user }}</span>
            <span class="acc-desc">{{ acc.desc }}</span>
          </el-tag>
        </div>

        <div class="login-tip">
          <el-icon><InfoFilled /></el-icon>
          <span>默认管理员：<b>admin / admin123</b>。首次使用建议修改密码。</span>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Avatar, Tools, CircleCheck, InfoFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: 'admin',
  password: 'admin123'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const demoAccounts = [
  { user: 'admin', pwd: 'admin123', type: 'danger', desc: '系统管理员' }
]

const fillAccount = acc => {
  loginForm.username = acc.user
  loginForm.password = acc.pwd
  ElMessage.info(`已填充账号：${acc.desc}`)
}

const handleLogin = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      await userStore.login(loginForm)
      ElMessage.success(`欢迎您，${userStore.userInfo?.realName || loginForm.username}！`)
      router.push('/dashboard')
    } catch (error) {
      // 拦截器已提示
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  width: 100%;
  display: flex;
  background: #f0f2f5;
  overflow: hidden;
}

/* 左侧品牌区 */
.login-left {
  flex: 1.1;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 50%, #3b6cb0 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}
.login-left::before {
  content: '';
  position: absolute; inset: 0;
  background:
    radial-gradient(circle at 20% 20%, rgba(255,255,255,0.12) 0%, transparent 40%),
    radial-gradient(circle at 80% 80%, rgba(255,255,255,0.08) 0%, transparent 40%);
  pointer-events: none;
}
.login-left::after {
  content: '';
  position: absolute; inset: 0;
  background-image:
    linear-gradient(transparent 95%, rgba(255,255,255,0.05) 95%),
    linear-gradient(90deg, transparent 95%, rgba(255,255,255,0.05) 95%);
  background-size: 40px 40px;
  pointer-events: none;
}
.brand { position: relative; z-index: 1; padding: 40px; max-width: 460px; }
.brand-logo {
  width: 72px; height: 72px; border-radius: 16px;
  background: rgba(255,255,255,0.15); border: 1px solid rgba(255,255,255,0.25);
  display: flex; align-items: center; justify-content: center;
  margin-bottom: 24px;
}
.brand h1 { margin: 0; font-size: 30px; letter-spacing: 1px; }
.brand-sub { color: #c9d6ee; font-size: 15px; margin: 10px 0 28px; }
.brand-features { list-style: none; padding: 0; margin: 0 0 32px; }
.brand-features li {
  display: flex; align-items: center; gap: 10px;
  padding: 8px 0; color: #e6ecf8; font-size: 14px;
}
.brand-features li .el-icon { color: #67c23a; font-size: 18px; }

/* 右侧登录区 */
.login-right {
  flex: 0.9;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 40px;
  position: relative;
}
.login-card {
  width: 100%; max-width: 420px;
  border-radius: 14px; border: none;
  box-shadow: 0 12px 40px rgba(30, 60, 114, 0.12);
}
.login-head { text-align: center; margin-bottom: 28px; }
.login-head h2 { margin: 0; color: #1e3c72; font-size: 24px; }
.login-head p { margin: 8px 0 0; color: #909399; font-size: 13px; }

.login-button {
  width: 100%; height: 44px;
  font-size: 16px; letter-spacing: 4px;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  border: none;
}
.login-button:hover { opacity: 0.92; }

.divider-text { color: #909399; font-size: 12px; }

.quick-accounts { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-bottom: 16px; }
.account-tag {
  cursor: pointer; padding: 8px 12px; height: auto;
  display: flex; align-items: center; gap: 6px;
}
.account-tag .acc-user { font-weight: bold; }
.account-tag .acc-desc { color: #909399; font-size: 12px; }

.login-tip {
  display: flex; align-items: flex-start; gap: 6px;
  background: #f5f7fa; border-radius: 6px;
  padding: 10px 12px; color: #606266; font-size: 12px; line-height: 1.6;
}
.login-tip .el-icon { color: #1e3c72; margin-top: 2px; }

@media (max-width: 900px) {
  .login-left { display: none; }
}
</style>
