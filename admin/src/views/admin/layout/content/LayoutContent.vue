<template>
  <a-layout class="flex gap-4">
    <a-layout-sider theme="light">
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
const logoSrc = ref<string>('');
getProfile();

onMounted(async () => {
  const data = await getAccountInfo();
  logoSrc.value = data?.logo;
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
</style>
