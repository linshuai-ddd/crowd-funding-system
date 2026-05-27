const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  // 关闭语法检查，防止因为多写一个空格就报错，开发体验更好
  lintOnSave: false,

  devServer: {
    port: 8080, // 前端项目启动端口
    open: true, // 启动后自动打开浏览器
    proxy: {
      // 匹配所有以 '/api' 开头的请求路径
      '/api': {
        // 后端接口地址 (请确保你的 Spring Boot yml 中配置的是 9090)
        target: 'http://localhost:9090',
        changeOrigin: true, // 允许跨域
        ws: true,
        // 【关键】这里不需要 pathRewrite
        // 前端请求：/api/common/upload
        // 转发给后端：http://localhost:9090/api/common/upload
        // 正好对应上后端 context-path，完美！
      }
    }
  },

  // 页面标题设置
  chainWebpack: config => {
    config.plugin('html').tap(args => {
      args[0].title = "区块链众筹平台";
      return args;
    })
  }
})