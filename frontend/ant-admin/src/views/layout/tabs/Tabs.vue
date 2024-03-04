<template>
  <div class="router-tabs mt-4">
    <a-tabs
      @edit="deleteTab"
      type="editable-card"
      hideAdd
      @change="tabClick"
      v-model:activeKey="currentTab"
    >
      <a-tab-pane
        :closable="item.closeable"
        :tab="item.title"
        v-for="item in routerHistory"
        :key="item.name"
      ></a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import router from '@/router';
import type { Key } from 'ant-design-vue/es/_util/type';
import { createRouterHistory, currentTab, routerHistory } from './tabs';

const tabClick = (item: Key) => {
  routerHistory.value.forEach(e => {
    if (e.name === item) {
      router.push({
        name: e.name,
      });
    }
  });
};

const deleteTab = (item: any) => {
  routerHistory.value = routerHistory.value.filter(e => e.name !== item);
  const lastIndex = routerHistory.value.length - 1;
  if (lastIndex === 1 || !routerHistory.value[lastIndex]) return;
  createRouterHistory(routerHistory.value[lastIndex]);
};
</script>

<style lang="scss" scoped>
.router-tabs {
  background: #f8f8f8;
  width: 100%;
  overflow-x: auto;
}
</style>
