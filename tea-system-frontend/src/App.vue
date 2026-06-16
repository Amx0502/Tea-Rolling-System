<template>
  <router-view />
</template>

<style>
:root {
  --tea-primary: #2e7d32;
  --tea-primary-light: #4caf50;
  --tea-primary-dark: #1b5e20;
  --tea-accent: #81c784;
  --tea-bg: #f0f7ee;
  --tea-card-bg: rgba(255, 255, 255, 0.95);
  --tea-text: #2c3e2c;
  --tea-text-light: #5a7d5a;
  --tea-border: #c8e6c9;
  --tea-gradient: linear-gradient(135deg, #1b5e20 0%, #2e7d32 50%, #4caf50 100%);
  --tea-waves: linear-gradient(180deg, #e8f5e9 0%, #f0f7ee 40%, #ffffff 100%);
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'PingFang SC', 'Microsoft YaHei', 'Helvetica Neue', Arial, sans-serif;
  background: var(--tea-bg);
  color: var(--tea-text);
}

/* 全局滚动条美化 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}
::-webkit-scrollbar-track {
  background: #f1f8e9;
}
::-webkit-scrollbar-thumb {
  background: #a5d6a7;
  border-radius: 3px;
}
::-webkit-scrollbar-thumb:hover {
  background: #66bb6a;
}

/* 全局卡片统一样式 */
.tea-card {
  background: var(--tea-card-bg) !important;
  border: 1px solid var(--tea-border) !important;
  border-radius: 16px !important;
  box-shadow: 0 4px 20px rgba(46, 125, 50, 0.08) !important;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}
.tea-card:hover {
  box-shadow: 0 8px 32px rgba(46, 125, 50, 0.15) !important;
}

/* 全局按钮 */
.tea-btn-primary {
  background: var(--tea-gradient) !important;
  border: none !important;
  border-radius: 8px !important;
  color: white !important;
  transition: all 0.3s ease;
}
.tea-btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(46, 125, 50, 0.4) !important;
}
</style>