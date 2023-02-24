<template>
  <div class="layout-header">
    <div class="flex justify-between align-center">
      <div class="flex flex-1">
        <div class="mr-4 flex gc-1 x-button px-4 align-center">
          <x-icon name="house"></x-icon>
          <span>返回</span>
        </div>

        <!-- 顶部图形工具栏 -->
      </div>
      <div>
        <x-icon name="pen" class="mr-1" size="14px"></x-icon>
        <span>中间模板标题</span>
      </div>
      <div class="flex-1 flex justify-right">

        <!-- 个人中心 -->
        <div class="pr-4">
          <div class="user flex flex-s cursor-pointer">
            <x-icon name="person" size="16px" @click="showLogin=true"></x-icon>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">import { showLogin } from './bus';


</script>

<style lang="scss" scoped>
.layout-header {
  line-height: 48px;
  height: 48px;
  background-color: #333;
  color: white;
  .user {
    width: 28px;
    height: 28px;
    border-radius: 50%;
    border: 1px solid #eee;
  }
}
</style>
