import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";
import { resolve } from "path";

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: [
      {
        find: "@",
        replacement: resolve(__dirname, "../src")
      }
    ],
    extensions: [".ts", ".js"]
  },
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: '@use "@/assets/style/variable.scss" as *;'
      }
    }
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          arco: ["@arco-design/web-vue"],
          chart: ["echarts"],
          vue: ["vue", "vue-router", "pinia", "@vueuse/core", "vue-i18n"]
        }
      }
    },
    chunkSizeWarningLimit: 400
  }
});
