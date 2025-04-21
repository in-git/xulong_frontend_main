import vue from '@vitejs/plugin-vue';
import autoprefixer from 'autoprefixer';
import { codeInspectorPlugin } from 'code-inspector-plugin';
import { visualizer } from 'rollup-plugin-visualizer';
import tailwindcss from 'tailwindcss';
import AutoImport from 'unplugin-auto-import/vite';
import { AntDesignVueResolver } from 'unplugin-vue-components/resolvers';
import Components from 'unplugin-vue-components/vite';
import { fileURLToPath, URL } from 'url';
import { defineConfig } from 'vite';
import OptimizationPersist from 'vite-plugin-optimize-persist';
import PkgConfig from 'vite-plugin-package-config';
import { port } from './program.config.json';
/* 配置信息 */
export default defineConfig(() => {
  const lifecycle = process.env.npm_lifecycle_event;
  return {
    base: '/',
    plugins: [
      PkgConfig(),
      OptimizationPersist(),
      vue(),
      codeInspectorPlugin({
        bundler: 'vite',
      }),
      AutoImport({
        dts: 'src/auto-imports.d.ts',
        imports: ['vue', 'vue-router', 'vue-i18n', 'pinia'],
        eslintrc: {
          enabled: true,
          filepath: './.eslintrc-auto-import.json',
          globalsPropValue: true,
        },
      }),
      Components({
        dts: 'src/components.d.ts',
        deep: true,
        dirs: ['src/components'],
        extensions: ['vue', 'tsx'],
        resolvers: [
          AntDesignVueResolver({
            importStyle: false,
            resolveIcons: true,
          }),
        ],
      }),

      lifecycle === 'report'
        ? visualizer({ open: true, brotliSize: true, filename: 'report.html' })
        : null,
    ],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url)),
      },
    },
    css: {
      preprocessorOptions: {
        less: {
          javascriptEnabled: true,
          modifyVars: {},
        },
      },
      loaderOptions: {
        less: {
          javascriptEnabled: true,
        },
      },
      postcss: {
        plugins: [tailwindcss, autoprefixer],
      } as any,
    },
    optimizeDeps: {
      include: ['@ant-design/icons-vue', 'ant-design-vue', 'vue-use'],
    },
    server: {
      proxy: {
        '/api': {
          target: 'http://localhost:4567/',
          changeOrigin: true,
          rewrite: path => path.replace(/^\/api/, ''),
        },
      },
      open: true,
      port,
    },
    build: {},
  };
});
