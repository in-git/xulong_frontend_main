<template>
  <a-layout>
    <a-card :bordered="false" :body-style="{ padding: 0 }">
      <LayoutHead :image="logoSrc"></LayoutHead>
    </a-card>
    <a-layout class="flex gap-4">
      <a-layout-sider theme="light">
        <LayoutSidebar />
      </a-layout-sider>
      <a-layout>
        <a-breadcrumb class="my-4">
          <a-breadcrumb-item>Home</a-breadcrumb-item>
          <a-breadcrumb-item>List</a-breadcrumb-item>
          <a-breadcrumb-item>App</a-breadcrumb-item>
        </a-breadcrumb>
        <a-layout-content :style="{ background: '#fff', padding: '24px', margin: 0, minHeight: '280px' }">
          <RouterView />
        </a-layout-content>
      </a-layout>
    </a-layout>
  </a-layout>
</template>
<script lang="ts" setup>
import LayoutHead from "../head/LayoutHead.vue"
import { getAccountInfo, getProfile } from '@/api/modules/user/utils'
import LayoutSidebar from '../sidebar/LayoutSidebar.vue'

const logoSrc = ref<string>('')
getProfile()

onMounted(async () => {
  const { logo } = await getAccountInfo()
  logoSrc.value = logo
})

</script>
<style lang="scss" scoped>
:deep(.ant-layout) {
  height: calc(100vh - 36px) !important;

}
</style>
