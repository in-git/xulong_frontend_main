<template>
  <a-layout>
    <a-layout-header class="header">
      <LayoutHead :image="logoSrc"></LayoutHead>
    </a-layout-header>
    <a-layout>
      <a-layout-sider width="200" style="background: #fff">
        <LayoutSidebar />
      </a-layout-sider>
      <a-layout style="padding: 0 24px 24px">
        <a-breadcrumb style="margin: 16px 0">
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
<style>
#components-layout-demo-top-side-2 .logo {
  float: left;
  width: 120px;
  height: 31px;
  margin: 16px 24px 16px 0;
  background: rgba(255, 255, 255, 0.3);
}

.ant-row-rtl #components-layout-demo-top-side-2 .logo {
  float: right;
  margin: 16px 0 16px 24px;
}

.site-layout-background {
  background: #fff;
}
</style>
