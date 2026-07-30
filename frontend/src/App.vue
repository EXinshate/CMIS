<template>
  <router-view />
</template>

<style>
html, body, #app {
  margin: 0;
  padding: 0;
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background-color: #f5f7fa;
}

/* ===== 通用页面样式 ===== */
.page-card { border-radius: 8px; }

/* 通用顶部统计卡片 */
.stat-row { margin-bottom: 12px; }
.stat-mini {
  border-radius: 8px;
  transition: transform 0.2s, box-shadow 0.2s;
}
.stat-mini:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(30, 60, 114, 0.12);
}
.stat-mini .sm-label { color: #909399; font-size: 12px; }
.stat-mini .sm-value { font-size: 22px; font-weight: bold; margin-top: 4px; }
.stat-mini .sm-icon {
  position: absolute; right: 12px; top: 12px; font-size: 28px; opacity: 0.85;
}

/* 通用工具栏 */
.toolbar {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 12px; flex-wrap: wrap; gap: 12px;
}
.toolbar-right { display: flex; gap: 8px; }

/* 通用分页 */
.pager { margin-top: 16px; display: flex; justify-content: flex-end; }

/* 通用演示提示 */
.demo-alert { margin: 0 0 12px; border-radius: 6px; }

/* 通用卡片头 */
.card-h {
  display: flex; align-items: center; gap: 6px;
  font-weight: bold; color: #303133;
}
.card-h .el-icon { color: #1e3c72; }
.ml-auto { margin-left: auto; }

/* 通用空状态 */
.empty-block {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 40px 0; color: #909399;
}
.empty-block .el-icon { font-size: 48px; margin-bottom: 12px; color: #c0c4cc; }
</style>