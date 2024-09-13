<template>
  <ConfigProvider :locale="zh_CN">
    <RouterView />
  </ConfigProvider>
</template>

<script setup lang="ts">
import { ConfigProvider, theme } from 'ant-design-vue';
import zh_CN from 'ant-design-vue/es/locale/zh_CN';
import './api/config/interceptor';
</script>

<style lang="scss" scoped></style>
