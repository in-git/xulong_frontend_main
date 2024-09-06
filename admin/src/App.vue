<template>
  <ConfigProvider :locale="zh_CN" :theme="{ algorithm }">
    <RouterView />
  </ConfigProvider>
</template>

<script setup lang="ts">
import { ConfigProvider, theme } from 'ant-design-vue';
import zh_CN from 'ant-design-vue/es/locale/zh_CN';
import './initial';
import { systemTheme } from './initial';

const themeMap: any = {
  dark: theme.darkAlgorithm,
  light: theme.defaultAlgorithm,
};

const algorithm = computed(() => themeMap[systemTheme.value]);
</script>

<style lang="scss" scoped></style>
