<template>
  <a-card :body-style="{ padding: '1rem', paddingTop: '0' }" class="my-4">
    <a-breadcrumb class="mt-4">
      <a-breadcrumb-item>Home</a-breadcrumb-item>
    </a-breadcrumb>
    <a-divider></a-divider>
    <a-tabs type="editable-card" hideAdd>
      <a-tab-pane tab="首页" v-for="item in tabs" :key="item">
        <slot></slot>
      </a-tab-pane>
    </a-tabs>
  </a-card>
</template>

<script setup lang="ts">

const tabs = [1, 2, 3, 4]
</script>

<style lang="scss" scoped>
:deep(.ant-tabs-tab) {
  padding: 4px 1rem !important;
  border-radius: 4px !important;
}
</style>
