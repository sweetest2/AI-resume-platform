<template>
  <router-view />
</template>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body {
  font-family: 'PingFang SC', 'Helvetica Neue', Helvetica, 'Hiragino Sans GB', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
}

/* Global card overrides */
.el-card {
  border-radius: 8px !important;
  border: 1px solid #ebeef5 !important;
}
.el-card__header {
  border-bottom: 1px solid #f0f0f0 !important;
  padding: 16px 20px !important;
}

/* Scrollbar */
::-webkit-scrollbar { width: 6px; height: 6px; }
::-webkit-scrollbar-thumb { background: #c0c4cc; border-radius: 3px; }
::-webkit-scrollbar-thumb:hover { background: #909399; }
::-webkit-scrollbar-track { background: transparent; }
</style>
