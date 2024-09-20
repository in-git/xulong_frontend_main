<template>
  <a-card :body-style="{ padding: '1rem', paddingTop: '0' }" :bordered="false">
    <div class="flex justify-between items-center mt-4 flex-1 px-4">
      <a-breadcrumb>
        <a-breadcrumb-item v-for="item in parentRouters" :key="item.path">
          {{ t(item.meta.title) }}
        </a-breadcrumb-item>
      </a-breadcrumb>
      <div class="flex gap-2">
        <a-tooltip title="清空所有标签">
          <a-button danger type="link" @click="clear" v-if="pageStore.$state.showTabs">
            <DeleteOutlined />
          </a-button>
        </a-tooltip>
        <SwitchIcon
          :hidden-icon="EyeInvisibleFilled"
          :visible-icon="EyeOutlined"
          v-model="pageStore.$state.showTabs"
        ></SwitchIcon>
      </div>
    </div>
    <a-divider class="my-4"></a-divider>
    <a-tabs
      v-if="pageStore.$state.showTabs"
      animated
      @tab-click="onSelect"
      v-model:active-key="currentRouter"
      type="editable-card"
      hideAdd
      @edit="onEdit"
      destroy-inactive-tab-pane
    >
      <a-tab-pane :tab="t(item.meta.title)" v-for="item in computedTab" :key="item.path">
        <slot></slot>
      </a-tab-pane>
    </a-tabs>
    <slot v-else></slot>
  </a-card>
</template>

<script setup lang="ts">
import type { UserRouter } from '@/api/modules/user/user';
import { findUserRouter, userMenus } from '@/api/modules/user/utils';
import { gotoRouter } from '@/router/utils';
import usePageStore from '@/store/pages';
import { currentRouter, parentRouters, listenedRouters, defaultRouter } from '../data/router';
import { EyeInvisibleFilled, EyeOutlined } from '@ant-design/icons-vue';

const { t } = useI18n();
const pageStore = usePageStore();

const onEdit = (path: any) => {
  let tabs = pageStore.$state.tabs;
  if (tabs.length === 1) return;
  let currentIndex = 0;
  pageStore.$state.tabs = tabs.filter((item: UserRouter, i) => {
    if (item.path !== path) {
      return item;
    } else {
      currentIndex = i;
    }
  });
  const last = pageStore.$state.tabs[currentIndex];
  if (last) {
    currentRouter.value = last.path;
    gotoRouter(currentRouter.value);
  }
};

const onSelect = (path: any) => {
  gotoRouter(path);
};
listenedRouters();

const clear = () => {
  pageStore.$state.tabs = [];
  gotoRouter('home');
};
const computedTab = computed(() => {
  if (pageStore.$state.tabs.length === 0) {
    let target = findUserRouter(userMenus.value, 'home');
    if (target) {
      return [target];
    }
    return [];
  }
  return pageStore.$state.tabs;
});
</script>

<style lang="scss" scoped>
:deep(.ant-tabs-tab) {
  padding: 4px 1rem !important;
  border-radius: 4px !important;
}
:deep(.ant-tabs-tabpanel) {
  height: 100% !important;
}
</style>
