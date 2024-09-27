<template>
  <ConfigProvider :locale="langMap[pageStore.$state.lang]">
    <RouterView />
  </ConfigProvider>
</template>

<script setup lang="ts">
import { ConfigProvider, theme } from 'ant-design-vue';
import './api/config/interceptor';
import usePageStore from './store/page';
import { langMap } from './i18';

const pageStore = usePageStore();
</script>

<style lang="scss" scoped></style>
