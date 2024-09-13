<template>
  <div>
    <ConfigProvider
      :locale="zh_CN"
      :theme="{ algorithm: themeMap[computedPageTheme.algorithm] }"
      :component-size="computedPageTheme.componentSize"
    >
      <RouterView />
    </ConfigProvider>
  </div>
</template>

<script setup lang="ts">
import { ConfigProvider, theme } from 'ant-design-vue';
import zh_CN from 'ant-design-vue/es/locale/zh_CN';
import './initial';
import usePageStore from './store/pages';
import { pageTheme } from './initial';

const themeMap: any = {
  dark: theme.darkAlgorithm,
  light: theme.defaultAlgorithm,
};
nextTick(() => {
  const pageStore = usePageStore();
  pageTheme.value.componentSize = pageStore.$state.componentSize;
});
const computedPageTheme = computed(() => pageTheme.value);
</script>
