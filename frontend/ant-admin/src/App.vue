<template>
  <ConfigProvider
    :theme="theme"
    :locale="locale"
    :componentSize="page.$state.size"
    :direction="page.$state.direction"
    :wave="{
      disabled: !page.$state.wave,
    }"
    :virtual="page.$state.virtual"
    :autoInsertSpaceInButton="page.$state.autoInsertSpaceInButton"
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
        <component :data="item.data" :is="item.component"></component>
      </Draggable>
    </div>
  </ConfigProvider>
</template>

<script setup lang="ts">
import Draggable from '@/components/draggable/Draggable.vue';
import { win } from '@/data/config/window';
import { ConfigProvider } from 'ant-design-vue';
import zhCN from 'ant-design-vue/es/locale/zh_CN';
import axios from 'axios';
import { pageStore } from './store/page/utils';

const locale = ref(zhCN);
const page = pageStore();
const theme = computed(() => {
  return {
    token: {
      colorPrimary: page.$state.theme,
      borderRadius: 2,
    },
  };
});

const setAxiosConfig = () => {
  /* timeout */
  axios.defaults.timeout = page.$state.timeout;
  axios.defaults.baseURL = page.$state.baseUrl;
};

const close = (id?: string) => {
  win.value = win.value.filter(e => e.id !== id);
};

onMounted(async () => {
  setAxiosConfig(); /* Load dynamic vue components for router */
});
</script>

<style lang="scss" scoped>
.windows {
  position: fixed;
  top: 0;
  left: 0;
  z-index: 100;
}
</style>
