<template>
  <el-container class="layout-container">
    <!-- 左侧菜单栏 -->
    <el-aside :width="isCollapse ? '64px' : '240px'" class="aside-menu">
      <div class="logo-box" :class="{ collapsed: isCollapse }" :title="'建筑工程材料进场验收登记与检测报告关联系统'">
        <div class="logo-mark">
          <el-icon :size="22"><Tools /></el-icon>
        </div>
        <div v-show="!isCollapse" class="logo-text">
          <div class="logo-title">项目全程</div>
        </div>
      </div>

      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical"
        background-color="#001529"
        text-color="#a6adb4"
        active-text-color="#ffffff"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>控制台概览</template>
        </el-menu-item>

        <el-sub-menu index="F1">
          <template #title>
            <el-icon><Box /></el-icon>
            <span>F1 基础数据</span>
          </template>
          <el-menu-item index="/basicdata/material">
            <el-icon><Goods /></el-icon><span>材料/物资字典</span>
          </el-menu-item>
          <el-menu-item index="/basicdata/project">
            <el-icon><OfficeBuilding /></el-icon><span>工程项目档案</span>
          </el-menu-item>
          <el-menu-item index="/basicdata/supplier">
            <el-icon><Avatar /></el-icon><span>供应商档案</span>
          </el-menu-item>
          <el-menu-item index="/basicdata/lab">
            <el-icon><Histogram /></el-icon><span>检测机构档案</span>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/acceptance">
          <el-icon><DocumentChecked /></el-icon>
          <template #title>F2 进场验收管理</template>
        </el-menu-item>

        <el-menu-item index="/sampling">
          <el-icon><List /></el-icon>
          <template #title>F3 取样送检管理</template>
        </el-menu-item>

        <el-menu-item index="/reports">
          <el-icon><Files /></el-icon>
          <template #title>F4 检测报告管理</template>
        </el-menu-item>

        <el-menu-item index="/report-links">
          <el-icon><Connection /></el-icon>
          <template #title>F5 报告多维关联</template>
        </el-menu-item>

        <el-menu-item index="/recheck">
          <el-icon><Warning /></el-icon>
          <template #title>F6 加倍复检管理</template>
        </el-menu-item>

        <el-menu-item index="/trace">
          <el-icon><Search /></el-icon>
          <template #title>F7 质量一码追溯</template>
        </el-menu-item>

        <el-menu-item index="/statistics">
          <el-icon><DataLine /></el-icon>
          <template #title>F8 数据驾驶舱</template>
        </el-menu-item>

        <el-menu-item index="/system/user">
          <el-icon><UserFilled /></el-icon>
          <template #title>F9 系统用户管理</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 右侧内容区域 -->
    <el-container>
      <!-- 顶部 Header -->
      <el-header class="header">
        <div class="header-left">
          <el-tooltip :content="isCollapse ? '展开菜单' : '收起菜单'" placement="bottom">
            <div class="collapse-btn" @click="isCollapse = !isCollapse">
              <el-icon :size="20">
                <Fold v-if="!isCollapse" />
                <Expand v-else />
              </el-icon>
            </div>
          </el-tooltip>

          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">
              <el-icon><HomeFilled /></el-icon> 首页
            </el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-tooltip content="刷新当前页" placement="bottom">
            <div class="header-icon" @click="reloadPage"><el-icon :size="18"><Refresh /></el-icon></div>
          </el-tooltip>
          <el-tooltip content="全屏" placement="bottom">
            <div class="header-icon" @click="toggleFullScreen">
              <el-icon :size="18"><FullScreen v-if="!isFullscreen" /><Aim v-else /></el-icon>
            </div>
          </el-tooltip>
          <el-tooltip content="清空缓存" placement="bottom">
            <div class="header-icon" @click="clearCache"><el-icon :size="18"><Delete /></el-icon></div>
          </el-tooltip>

          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-area">
              <el-avatar :size="32" class="avatar">
                {{ userInitial }}
              </el-avatar>
              <div class="user-text">
                <div class="user-name">
                  {{ userStore.userInfo?.realName || userStore.userInfo?.username || '系统管理员' }}
                </div>
                <div class="user-role">
                  {{ roleLabels[0] || '系统管理员' }}
                </div>
              </div>
              <el-icon style="margin-left:4px;color:#909399"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  <div style="display:flex;flex-direction:column;line-height:1.4">
                    <span>当前用户：{{ userStore.userInfo?.username || '未登录' }}</span>
                    <span style="color:#909399;font-size:12px">{{ roleLabels.join(' / ') || '系统管理员' }}</span>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided command="dashboard">
                  <el-icon><HomeFilled /></el-icon> 返回首页
                </el-dropdown-item>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon> 个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容 View -->
      <el-main class="main-content">
        <router-view v-slot="{ Component, route }">
          <transition name="fade" mode="out-in">
            <component :is="Component" :key="route.fullPath" />
          </transition>
        </router-view>

        <div class="footer-tip">
          建筑工程材料进场验收登记与检测报告关联系统 &nbsp;|&nbsp;
          数据每 60 秒自动刷新 &nbsp;|&nbsp; © 2026
        </div>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Fold, Expand, ArrowDown, Refresh, FullScreen, Aim, Delete, SwitchButton,
  DataAnalysis, Box, Goods, OfficeBuilding, Avatar, Histogram, User, UserFilled,
  DocumentChecked, List, Files, Connection, Warning, Search, DataLine,
  HomeFilled, Tools
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const isFullscreen = ref(false)

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '')

const userInitial = computed(() => {
  const name =
    userStore.userInfo?.realName || userStore.userInfo?.username || 'A'
  return name.substring(0, 1).toUpperCase()
})

const roleLabelMap = {
  ADMIN: '系统管理员', SUPERVISOR: '项目监理', MATERIAL: '材料员',
  TESTER: '检测员', CLERK: '业务员'
}
const roleLabels = computed(() => {
  const roles = userStore.userInfo?.roles || []
  return roles.map(r => roleLabelMap[r] || r)
})

const handleCommand = async command => {
  if (command === 'logout') {
    await ElMessageBox.confirm('确定退出当前账号吗？', '提示', { type: 'warning' })
      .catch(() => null)
      .then(res => {
        if (res) userStore.logout()
      })
  } else if (command === 'dashboard') {
    router.push('/dashboard')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

const reloadPage = () => {
  router.replace({ path: '/redirect' + route.fullPath }).catch(() => {
    window.location.reload()
  })
}

const toggleFullScreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
    isFullscreen.value = true
  } else {
    document.exitFullscreen()
    isFullscreen.value = false
  }
}

const clearCache = () => {
  ElMessageBox.confirm('确定清空浏览器缓存并重新加载吗？', '清空缓存', { type: 'warning' })
    .then(() => {
      localStorage.clear()
      sessionStorage.clear()
      window.location.reload()
    })
    .catch(() => null)
}

onMounted(() => {
  if (!userStore.userInfo && localStorage.getItem('cmis_token')) {
    userStore.getUserInfo().catch(() => {})
  }
})
</script>

<style scoped>
.layout-container { height: 100vh; }

.aside-menu {
  background-color: #001529;
  box-shadow: 2px 0 6px rgba(0, 21, 41, 0.35);
  overflow-x: hidden;
  transition: width 0.25s ease;
}
.aside-menu :deep(.el-menu) { border-right: none; }

/* Logo 区域 */
.logo-box {
  height: 60px;
  display: flex; align-items: center; gap: 12px;
  padding: 0 16px;
  background: linear-gradient(135deg, #002140 0%, #002b55 100%);
  border-bottom: 1px solid rgba(255,255,255,0.06);
  overflow: hidden;
}
.logo-box.collapsed { padding: 0; justify-content: center; }
.logo-mark {
  width: 36px; height: 36px;
  border-radius: 8px;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  display: flex; align-items: center; justify-content: center;
  color: #fff;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(30, 60, 114, 0.4);
}
.logo-text { color: #fff; line-height: 1.2; overflow: hidden; }
.logo-title { font-size: 14px; font-weight: bold; }
.logo-sub { font-size: 11px; color: #8da3c8; margin-top: 2px; }

/* 顶部 Header */
.header {
  background: #fff;
  display: flex; justify-content: space-between; align-items: center;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
  height: 56px;
  box-shadow: 0 1px 4px rgba(0,21,41,0.04);
}
.header-left { display: flex; align-items: center; gap: 16px; }
.collapse-btn {
  width: 36px; height: 36px;
  display: flex; align-items: center; justify-content: center;
  border-radius: 6px;
  cursor: pointer; color: #606266;
  transition: all 0.2s;
}
.collapse-btn:hover { background: #f0f2f5; color: #1e3c72; }

.breadcrumb { font-size: 14px; }
.breadcrumb :deep(.el-breadcrumb__item:first-child) { display: flex; align-items: center; }

.header-right { display: flex; align-items: center; gap: 6px; }
.header-icon {
  width: 36px; height: 36px;
  display: flex; align-items: center; justify-content: center;
  border-radius: 6px;
  cursor: pointer; color: #606266;
  transition: all 0.2s;
}
.header-icon:hover { background: #f0f2f5; color: #1e3c72; }

.user-area {
  display: flex; align-items: center; gap: 8px;
  padding: 4px 10px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
}
.user-area:hover { background: #f0f2f5; }
.avatar {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: #fff; font-weight: bold;
}
.user-text { line-height: 1.2; }
.user-name { font-size: 13px; color: #303133; font-weight: 600; }
.user-role { font-size: 11px; color: #909399; margin-top: 2px; }

/* 主内容区 */
.main-content {
  background-color: #f0f2f5;
  padding: 16px;
  overflow: auto;
  display: flex; flex-direction: column;
}
.footer-tip {
  text-align: center; color: #c0c4cc;
  font-size: 12px; padding: 16px 0 4px;
  margin-top: auto;
}

/* 路由切换动画 */
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
