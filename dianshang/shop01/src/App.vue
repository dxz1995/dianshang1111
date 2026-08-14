<!--
  App.vue - 应用根组件

  作为整个 Vue 应用的最外层组件，职责非常简单：
  1. 提供 <router-view/> 占位符，由 Vue Router 根据当前路由渲染对应的页面组件
  2. 设置全局基础样式（字体、背景色等）
-->
<template>
  <!-- 路由出口：根据当前 URL 匹配并渲染对应的视图组件 -->
  <router-view />
</template>

<style>
/* 全局基础样式，作用于整个应用 */
#app {
  /* 字体优先级：Avenir（西文无衬线） > Helvetica > Arial > 系统默认无衬线字体 */
  font-family: Avenir, Helvetica, Arial, sans-serif;
  /* WebKit 内核字体抗锯齿渲染，使字体在屏幕上更清晰平滑 */
  -webkit-font-smoothing: antialiased;
  /* macOS Firefox 字体抗锯齿渲染 */
  -moz-osx-font-smoothing: grayscale;
  /* 全局浅灰色背景，作为页面底色 */
  background-color: #f5f5f5;
}
</style>
<script setup lang="ts">
</script>