// vite.config.mts
import vue from "file:///G:/git/xl_frontend/core-admin/node_modules/.store/@vitejs+plugin-vue@4.6.2/node_modules/@vitejs/plugin-vue/dist/index.mjs";
import { codeInspectorPlugin } from "file:///G:/git/xl_frontend/core-admin/node_modules/.store/code-inspector-plugin@0.16.3/node_modules/code-inspector-plugin/dist/index.mjs";
import { resolve } from "path";
import UnoCss from "file:///G:/git/xl_frontend/core-admin/node_modules/.store/unocss@66.1.2/node_modules/unocss/dist/vite.mjs";
import AutoImport from "file:///G:/git/xl_frontend/core-admin/node_modules/.store/unplugin-auto-import@0.17.8/node_modules/unplugin-auto-import/dist/vite.js";
import Components from "file:///G:/git/xl_frontend/core-admin/node_modules/.store/unplugin-vue-components@0.26.0/node_modules/unplugin-vue-components/dist/vite.js";
import { defineConfig } from "file:///G:/git/xl_frontend/core-admin/node_modules/.store/vite@5.4.19/node_modules/vite/dist/node/index.js";
var __vite_injected_original_dirname = "G:\\git\\xl_frontend\\core-admin";
var vite_config_default = defineConfig({
  plugins: [
    vue(),
    codeInspectorPlugin({
      bundler: "vite"
    }),
    UnoCss({ configFile: "./uno.config.ts" }),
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
      dirs: ["src/hook", "src/api/service"]
    })
  ],
  resolve: {
    alias: [
      {
        find: "@",
        replacement: resolve(__vite_injected_original_dirname, "./src")
      },
      {
        find: "assets",
        replacement: resolve(__vite_injected_original_dirname, "./src/assets")
      },
      {
        find: "vue-i18n",
        replacement: "vue-i18n/dist/vue-i18n.cjs.js"
        // Resolve the i18n warning issue
      },
      {
        find: "vue",
        replacement: "vue/dist/vue.esm-bundler.js"
        // compile template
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
        api: "modern-compiler",
        // or 'modern'
        silenceDeprecations: ["legacy-js-api"]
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
    chunkSizeWarningLimit: 2e3
  },
  server: {
    open: true,
    // fs: {
    //   strict: true
    // },
    port: 9999
  },
  /* 切换分支时，会导致浏览器找不到Vite相关文件，需要排除 */
  optimizeDeps: {
    exclude: [
      "chunk-NWF4X5GZ",
      "chunk-CCEL3GHP",
      "chunk-ZUMGVBFX",
      "chunk-XR6X47R7",
      "chunk-BDNKYNRE",
      "chunk-F5AIDYMH",
      "chunk-5ZY3I6JC",
      "chunk-NM6B6QPK",
      "chunk-2M5QIUPN",
      "chunk-WQJF76DH",
      "chunk-SA3NQFXU",
      "chunk-X6COC45P",
      "chunk-23EU7ABK"
      //在这里去除对应的文件
    ]
    // 将问题依赖项添加到 exclude 中
  }
});
export {
  vite_config_default as default
};
//# sourceMappingURL=data:application/json;base64,ewogICJ2ZXJzaW9uIjogMywKICAic291cmNlcyI6IFsidml0ZS5jb25maWcubXRzIl0sCiAgInNvdXJjZXNDb250ZW50IjogWyJjb25zdCBfX3ZpdGVfaW5qZWN0ZWRfb3JpZ2luYWxfZGlybmFtZSA9IFwiRzpcXFxcZ2l0XFxcXHhsX2Zyb250ZW5kXFxcXGNvcmUtYWRtaW5cIjtjb25zdCBfX3ZpdGVfaW5qZWN0ZWRfb3JpZ2luYWxfZmlsZW5hbWUgPSBcIkc6XFxcXGdpdFxcXFx4bF9mcm9udGVuZFxcXFxjb3JlLWFkbWluXFxcXHZpdGUuY29uZmlnLm10c1wiO2NvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9pbXBvcnRfbWV0YV91cmwgPSBcImZpbGU6Ly8vRzovZ2l0L3hsX2Zyb250ZW5kL2NvcmUtYWRtaW4vdml0ZS5jb25maWcubXRzXCI7aW1wb3J0IHZ1ZSBmcm9tIFwiQHZpdGVqcy9wbHVnaW4tdnVlXCI7XG5pbXBvcnQgeyBjb2RlSW5zcGVjdG9yUGx1Z2luIH0gZnJvbSBcImNvZGUtaW5zcGVjdG9yLXBsdWdpblwiO1xuaW1wb3J0IHsgcmVzb2x2ZSB9IGZyb20gXCJwYXRoXCI7XG5pbXBvcnQgVW5vQ3NzIGZyb20gXCJ1bm9jc3Mvdml0ZVwiO1xuaW1wb3J0IEF1dG9JbXBvcnQgZnJvbSBcInVucGx1Z2luLWF1dG8taW1wb3J0L3ZpdGVcIjtcbmltcG9ydCBDb21wb25lbnRzIGZyb20gXCJ1bnBsdWdpbi12dWUtY29tcG9uZW50cy92aXRlXCI7XG5pbXBvcnQgeyBkZWZpbmVDb25maWcgfSBmcm9tIFwidml0ZVwiO1xuXG5leHBvcnQgZGVmYXVsdCBkZWZpbmVDb25maWcoe1xuICBwbHVnaW5zOiBbXG4gICAgdnVlKCksXG4gICAgY29kZUluc3BlY3RvclBsdWdpbih7XG4gICAgICBidW5kbGVyOiBcInZpdGVcIlxuICAgIH0pLFxuICAgIFVub0Nzcyh7IGNvbmZpZ0ZpbGU6IFwiLi91bm8uY29uZmlnLnRzXCIgfSksXG4gICAgQ29tcG9uZW50cyh7XG4gICAgICAvLyBcdTgxRUFcdTUyQThcdTUyQTBcdThGN0RcdTc2ODRcdTdFQzRcdTRFRjZcdTc2RUVcdTVGNTVcdUZGMENcdTlFRDhcdThCQTRcdTUwM0NcdTRFM0EgWydzcmMvY29tcG9uZW50cyddXG4gICAgICBkaXJzOiBbXCJzcmMvY29tcG9uZW50c1wiXSxcbiAgICAgIC8vIFx1N0VDNFx1NEVGNlx1NTQwRFx1NzlGMFx1NTMwNVx1NTQyQlx1NzZFRVx1NUY1NVx1RkYwQ1x1OTYzMlx1NkI2Mlx1NTQwQ1x1NTQwRFx1N0VDNFx1NEVGNlx1NTFCMlx1N0E4MVxuICAgICAgZGlyZWN0b3J5QXNOYW1lc3BhY2U6IGZhbHNlLFxuICAgICAgLy8gXHU2MzA3XHU1QjlBXHU3QzdCXHU1NzhCXHU1OEYwXHU2NjBFXHU2NTg3XHU0RUY2XHVGRjBDXHU0RTNBdHJ1ZVx1NjVGNlx1NTcyOFx1OTg3OVx1NzZFRVx1NjgzOVx1NzZFRVx1NUY1NVx1NTIxQlx1NUVGQVxuICAgICAgZHRzOiBcIi4vY29tcG9uZW50cy5kLnRzXCJcbiAgICB9KSxcbiAgICBBdXRvSW1wb3J0KHtcbiAgICAgIGltcG9ydHM6IFtcbiAgICAgICAgXCJ2dWVcIixcbiAgICAgICAgXCJ2dWUtcm91dGVyXCIsXG4gICAgICAgIFwiQHZ1ZXVzZS9jb3JlXCIsXG4gICAgICAgIHtcbiAgICAgICAgICBheGlvczogW1tcImRlZmF1bHRcIiwgXCJheGlvc1wiXV1cbiAgICAgICAgfSxcbiAgICAgICAge1xuICAgICAgICAgIG5hbm9pZDogW1wibmFub2lkXCJdXG4gICAgICAgIH1cbiAgICAgIF0sXG4gICAgICBkdHM6IFwiLi9hdXRvLWltcG9ydHMuZC50c1wiLFxuICAgICAgdnVlVGVtcGxhdGU6IHRydWUsXG4gICAgICBkaXJzOiBbXCJzcmMvaG9va1wiLCBcInNyYy9hcGkvc2VydmljZVwiXVxuICAgIH0pXG4gIF0sXG4gIHJlc29sdmU6IHtcbiAgICBhbGlhczogW1xuICAgICAge1xuICAgICAgICBmaW5kOiBcIkBcIixcbiAgICAgICAgcmVwbGFjZW1lbnQ6IHJlc29sdmUoX19kaXJuYW1lLCBcIi4vc3JjXCIpXG4gICAgICB9LFxuICAgICAge1xuICAgICAgICBmaW5kOiBcImFzc2V0c1wiLFxuICAgICAgICByZXBsYWNlbWVudDogcmVzb2x2ZShfX2Rpcm5hbWUsIFwiLi9zcmMvYXNzZXRzXCIpXG4gICAgICB9LFxuICAgICAge1xuICAgICAgICBmaW5kOiBcInZ1ZS1pMThuXCIsXG4gICAgICAgIHJlcGxhY2VtZW50OiBcInZ1ZS1pMThuL2Rpc3QvdnVlLWkxOG4uY2pzLmpzXCIgLy8gUmVzb2x2ZSB0aGUgaTE4biB3YXJuaW5nIGlzc3VlXG4gICAgICB9LFxuICAgICAge1xuICAgICAgICBmaW5kOiBcInZ1ZVwiLFxuICAgICAgICByZXBsYWNlbWVudDogXCJ2dWUvZGlzdC92dWUuZXNtLWJ1bmRsZXIuanNcIiAvLyBjb21waWxlIHRlbXBsYXRlXG4gICAgICB9XG4gICAgXSxcbiAgICBleHRlbnNpb25zOiBbXCIudHNcIiwgXCIuanNcIl1cbiAgfSxcbiAgZGVmaW5lOiB7XG4gICAgXCJwcm9jZXNzLmVudlwiOiB7fVxuICB9LFxuICBjc3M6IHtcbiAgICBwcmVwcm9jZXNzb3JPcHRpb25zOiB7XG4gICAgICBzY3NzOiB7XG4gICAgICAgIGFwaTogXCJtb2Rlcm4tY29tcGlsZXJcIiwgLy8gb3IgJ21vZGVybidcbiAgICAgICAgc2lsZW5jZURlcHJlY2F0aW9uczogW1wibGVnYWN5LWpzLWFwaVwiXVxuICAgICAgfVxuICAgIH1cbiAgfSxcbiAgYnVpbGQ6IHtcbiAgICByb2xsdXBPcHRpb25zOiB7XG4gICAgICBvdXRwdXQ6IHtcbiAgICAgICAgbWFudWFsQ2h1bmtzOiB7XG4gICAgICAgICAgYXJjbzogW1wiQGFyY28tZGVzaWduL3dlYi12dWVcIl0sXG4gICAgICAgICAgY2hhcnQ6IFtcImVjaGFydHNcIl0sXG4gICAgICAgICAgdnVlOiBbXCJ2dWVcIiwgXCJ2dWUtcm91dGVyXCIsIFwicGluaWFcIiwgXCJAdnVldXNlL2NvcmVcIiwgXCJ2dWUtaTE4blwiXVxuICAgICAgICB9XG4gICAgICB9XG4gICAgfSxcbiAgICBjaHVua1NpemVXYXJuaW5nTGltaXQ6IDIwMDBcbiAgfSxcbiAgc2VydmVyOiB7XG4gICAgb3BlbjogdHJ1ZSxcbiAgICAvLyBmczoge1xuICAgIC8vICAgc3RyaWN0OiB0cnVlXG4gICAgLy8gfSxcbiAgICBwb3J0OiA5OTk5XG4gIH0sXG4gIC8qIFx1NTIwN1x1NjM2Mlx1NTIwNlx1NjUyRlx1NjVGNlx1RkYwQ1x1NEYxQVx1NUJGQ1x1ODFGNFx1NkQ0Rlx1ODlDOFx1NTY2OFx1NjI3RVx1NEUwRFx1NTIzMFZpdGVcdTc2RjhcdTUxNzNcdTY1ODdcdTRFRjZcdUZGMENcdTk3MDBcdTg5ODFcdTYzOTJcdTk2NjQgKi9cbiAgb3B0aW1pemVEZXBzOiB7XG4gICAgZXhjbHVkZTogW1xuICAgICAgXCJjaHVuay1OV0Y0WDVHWlwiLFxuICAgICAgXCJjaHVuay1DQ0VMM0dIUFwiLFxuICAgICAgXCJjaHVuay1aVU1HVkJGWFwiLFxuICAgICAgXCJjaHVuay1YUjZYNDdSN1wiLFxuICAgICAgXCJjaHVuay1CRE5LWU5SRVwiLFxuICAgICAgXCJjaHVuay1GNUFJRFlNSFwiLFxuICAgICAgXCJjaHVuay01WlkzSTZKQ1wiLFxuICAgICAgXCJjaHVuay1OTTZCNlFQS1wiLFxuICAgICAgXCJjaHVuay0yTTVRSVVQTlwiLFxuICAgICAgXCJjaHVuay1XUUpGNzZESFwiLFxuICAgICAgXCJjaHVuay1TQTNOUUZYVVwiLFxuICAgICAgXCJjaHVuay1YNkNPQzQ1UFwiLFxuICAgICAgXCJjaHVuay0yM0VVN0FCS1wiIC8vXHU1NzI4XHU4RkQ5XHU5MUNDXHU1M0JCXHU5NjY0XHU1QkY5XHU1RTk0XHU3Njg0XHU2NTg3XHU0RUY2XG4gICAgXSAvLyBcdTVDMDZcdTk1RUVcdTk4OThcdTRGOURcdThENTZcdTk4NzlcdTZERkJcdTUyQTBcdTUyMzAgZXhjbHVkZSBcdTRFMkRcbiAgfVxufSk7XG4iXSwKICAibWFwcGluZ3MiOiAiO0FBQW1SLE9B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
