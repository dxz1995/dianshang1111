const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    historyApiFallback: true,
    // 对接真实后端时（.env 中 VUE_APP_USE_MOCK=false），将 /api 代理到 Spring Boot
    proxy: {
      '/api': {
        target: process.env.VUE_APP_API_TARGET || 'http://localhost:8080',
        changeOrigin: true
      },
      '/ws': {
        target: process.env.VUE_APP_API_TARGET || 'http://localhost:8080',
        ws: true,
        changeOrigin: true
      }
    }
  }
})
