<template>
  <div class="router-tabs flex align-center">
    <div class="tabs gc-4" ref="tagRef">
      <div
        v-for="(item, key) in routerHistory"
        :key="item.name"
        class="tab"
        :class="{ active: item.name === currentTab }"
        @click="tabClick(item.name)"
        @contextmenu="setContextmenu(item)"
      >
        <span class="mr-4 text-12">{{ item.name }}</span>
        <span class="text-12 close" @click="deleteTab(item.name)" v-show="item.closeable">
          <CloseOutlined />
        </span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { contextmenuConfig } from '@/components/contextmenu/bus';
import router from '@/router';
import { CloseOutlined, DeleteOutlined, ReloadOutlined } from '@ant-design/icons-vue';
import { useSortable } from '@vueuse/integrations/useSortable';
import nProgress from 'nprogress';
import {
  createRouterHistory,
  currentTab,
  routerHistory,
  routerKey,
  type RouterHistory,
} from './tabs';

const tagRef = ref();
nextTick(() => {
  useSortable(tagRef, routerHistory, {
    animation: 200,
  });
});
const tabClick = (item: string) => {
  currentTab.value = item;
  routerHistory.value.forEach(e => {
    if (e.name === item) {
      router.push({
        name: e.name,
      });
    }
  });
};

const deleteTab = (item: string) => {
  routerHistory.value = routerHistory.value.filter(e => e.name !== item);
  const lastIndex = routerHistory.value.length - 1;
  if (lastIndex === -1 || !routerHistory.value[lastIndex]) {
    return;
  }
  createRouterHistory(routerHistory.value[lastIndex]);
};
const setContextmenu = (item: RouterHistory) => {
  const e = window.event as MouseEvent;
  e.preventDefault();
  contextmenuConfig.value = {
    show: true,
    left: e.x,
    top: e.y,
    target: e.target as HTMLElement,
    contextmenu: [
      {
        title: 'Close',
        icon: markRaw(CloseOutlined),
        action() {
          deleteTab(contextmenuConfig.value.data.name);
        },
      },
      {
        title: 'Close others',
        icon: markRaw(DeleteOutlined),
        action() {},
      },
      {
        title: 'Reload',
        icon: markRaw(ReloadOutlined),
        action() {
          nProgress.start();
          routerKey.value = !routerKey.value;
          nProgress.done();
        },
      },
    ],
    data: item,
  };
};
</script>

<style lang="scss" scoped>
@import './style';
</style>
