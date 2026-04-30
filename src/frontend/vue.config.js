const { defineConfig } = require('@vue/cli-service');

module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
      port: 8080,
      allowedHosts: 'all',
      proxy: {
          '/api': {
              target: 'http://localhost:8082',
              ws: true,
              changeOrigin: true,
              secure: false,
          }
      },
    },
    lintOnSave: false
});
