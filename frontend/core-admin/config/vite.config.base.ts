import vue from "@vitejs/plugin-vue";
import { resolve } from "path";
import { defineConfig } from "vite";
import viteImagemin from "./plugin/imagemin";

export default defineConfig({
  plugins: [vue(), viteImagemin()],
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
        replacement: "vue-i18n/dist/vue-i18n.cjs.js"
      },
      {
        find: "vue",
        replacement: "vue/dist/vue.esm-bundler.js"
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
  }
});
