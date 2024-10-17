<template>
  <a-layout class="flex gap-4">
    <a-layout-sider theme="light" :collapsed="store.$state.collapsed">
      <LayoutSidebar :image="logoSrc" />
    </a-layout-sider>
    <a-layout class="flex flex-col gap-4">
      <LayoutHead></LayoutHead>
      <a-layout>
        <a-layout-content class="h-full">
          <Tabs>
            <RouterView />
          </Tabs>
        </a-layout-content>
      </a-layout>
    </a-layout>
  </a-layout>
</template>
<script lang="ts" setup>
import LayoutHead from '../head/LayoutHead.vue';
import { getAccountInfo, getProfile } from '@/api/modules/user/utils';
import LayoutSidebar from '../sidebar/LayoutSidebar.vue';
import Tabs from '../tabs/Tabs.vue';
import usePageStore from '@/store/pages';
import { useDark } from '@vueuse/core';
import { SYS_THEME } from '@/enum/system';

const store = usePageStore();
const logoSrc = ref<string>('');

getProfile();
const setAccountInfo = async () => {
  const data = await getAccountInfo();
  if (!data) return;
  logoSrc.value = data?.logo;
  const isDark = useDark();
  isDark.value = data.theme === SYS_THEME.DARK;
};
onMounted(async () => {
  setAccountInfo();
});
</script>
<style lang="scss" scoped>
:deep(.ant-layout) {
  height: calc(100vh) !important;
  overflow-y: auto;
}
:deep(.ant-tabs-tabpanel) {
  height: 100% !important;
}
.sidebar-default {
  position: relative;
}
.sidebar-float {
  left: 0;
  top: 0;
  height: 100vh;
  z-index: 100;
}
</style>
