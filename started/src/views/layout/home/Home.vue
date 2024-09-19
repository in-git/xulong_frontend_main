<template>
  <a-layout class="h-[100vh]">
    <a-layout-header>启动中心</a-layout-header>

    <a-layout-content>
      <RouterView />
    </a-layout-content>
    <a-layout-footer>
      <div class="text-center">
        <span class="text-center text-gray-400">旭龙物联项目启动中心</span>
      </div>
    </a-layout-footer>
  </a-layout>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.ant-layout-header {
  color: white;
}
</style>
