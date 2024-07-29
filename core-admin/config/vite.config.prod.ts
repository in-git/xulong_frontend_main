import { defineConfig } from "vite";
import { resolve } from "path";
import AutoImport from "unplugin-auto-import/vite";
import Components from "unplugin-vue-components/vite";
import vue from "@vitejs/plugin-vue";

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      dts: "src/auto-imports.d.ts",
      imports: ["vue", "vue-router"],
      eslintrc: {
        enabled: true,
        filepath: "./.eslintrc-auto-import.json",
        globalsPropValue: true
      }
    }),
    Components({
      dts: "src/components.d.ts",
      deep: true,
      dirs: ["src/components"],
      extensions: ["vue", "tsx"]
    })
  ],
  resolve: {
    alias: [
      {
        find: "@",
        replacement: resolve(__dirname, "../src")
      },
      {
        find: "assets",
        replacement: resolve(__dirname, "../src/assets")
      },
      {
        find: "vue-i18n",
        replacement: "vue-i18n/dist/vue-i18n.cjs.js" // Resolve the i18n warning issue
      },
      {
        find: "vue",
        replacement: "vue/dist/vue.esm-bundler.js" // compile template
      }
    ],
    extensions: [".ts", ".js"]
  },
  define: {
    "process.env": {}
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
    chunkSizeWarningLimit: 2000
  },
  server: {
    open: true,
    fs: {
      strict: true
    },
    port: 9999
  }
});
