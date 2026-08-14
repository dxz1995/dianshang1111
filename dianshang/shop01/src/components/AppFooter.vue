<template>
  <footer class="app-footer">
    <div class="links">
      <span>关于我们</span><i>|</i>
      <span>商家入驻</span><i>|</i>
      <span>服务中心</span><i>|</i>
      <span>隐私政策</span>
    </div>
    <p class="copyright">© 2026 优品商城 · 多角色电商平台 Demo（前端架构演示）</p>
  </footer>
</template>

<style scoped>
.app-footer {
  margin-top: 30px;
  padding: 24px 0;
  text-align: center;
  background: #fff;
  border-top: 1px solid var(--border);
  color: var(--text-secondary);
  font-size: 13px;
}
.links span {
  cursor: pointer;
  margin: 0 6px;
}
.links span:hover {
  color: var(--brand);
}
.links i {
  color: #ddd;
  font-style: normal;
}
.copyright {
  margin: 10px 0 0;
}
</style>
