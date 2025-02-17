import { defineConfig } from "vite";
import autoprefixer from "autoprefixer";
import { resolve } from "path";
import AutoImport from "unplugin-auto-import/vite";
import Components from "unplugin-vue-components/vite";
import vue from "@vitejs/plugin-vue";
import tailwindcss from "tailwindcss";
import PkgConfig from "vite-plugin-package-config";
import OptimizationPersist from "vite-plugin-optimize-persist";
import { codeInspectorPlugin } from "code-inspector-plugin";

export default defineConfig({
  plugins: [
    PkgConfig(),
    OptimizationPersist(),
    vue(),
    codeInspectorPlugin({
      bundler: "vite"
    }),
    Components({
      // 自动加载的组件目录，默认值为 ['src/components']
      dirs: ["src/components"],
      // 组件名称包含目录，防止同名组件冲突
      directoryAsNamespace: false,
      // 指定类型声明文件，为true时在项目根目录创建
      dts: "./components.d.ts"
    }),
    AutoImport({
      imports: [
        "vue",
        "vue-router",
        "@vueuse/core",
        {
          axios: [["default", "axios"]]
        },
        {
          nanoid: ["nanoid"]
        }
      ],
      dts: "./auto-imports.d.ts",
      vueTemplate: true,
      dirs: ["src/hook"]
    })
  ],
  resolve: {
    alias: [
      {
        find: "@",
        replacement: resolve(__dirname, "./src")
      },
      {
        find: "assets",
        replacement: resolve(__dirname, "./src/assets")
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
        api: "modern-compiler", // or 'modern'
        silenceDeprecations: ["legacy-js-api"]
      }
    },
    postcss: {
      plugins: [tailwindcss(), autoprefixer()]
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
