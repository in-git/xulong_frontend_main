<template>
  <ConfigProvider
    :theme="theme"
    :locale="locale"
    :componentSize="store.$state.size"
    :direction="store.$state.direction"
    :wave="{
      disabled: !store.$state.wave,
    }"
    :virtual="store.$state.virtual"
    :autoInsertSpaceInButton="store.$state.autoInsertSpaceInButton"
  >
    <!--  -->
    <router-view />
    <!--  -->
    <div class="windows">
      <Draggable
        v-for="(item, key) in win"
        :key="key"
        :w="item.w"
        :h="item.h"
        :z="item.z"
        :title="item.title"
        :component="item.component"
        :show="item.show"
        :id="item.id"
        @close="close(item.id)"
      >
        <component :is="item.component"></component>
      </Draggable>
    </div>
  </ConfigProvider>
</template>

<script setup lang="ts">
import Draggable from '@/components/draggable/Draggable.vue';
import { win } from '@/data/config/window';
import { ConfigProvider } from 'ant-design-vue';
import zhCN from 'ant-design-vue/es/locale/zh_CN';

import { pageStore } from './store/page/utils';

const locale = ref(zhCN);
const store = pageStore();
const theme = computed(() => {
  return {
    token: {
      colorPrimary: store.$state.theme,
    },
  };
});

const close = (id?: string) => {
  win.value = win.value.filter(e => e.id !== id);
};
</script>

<style lang="scss" scoped>
.windows {
  position: fixed;
  top: 0;
  left: 0;
}
</style>
