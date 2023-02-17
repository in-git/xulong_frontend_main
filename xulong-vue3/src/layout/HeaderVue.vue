<template>
  <div class="layout-header">
    <div class="flex justify-between align-center">
      <div class="flex flex-1">
        <div class="mr-4 flex gc-1 x-button px-2">
          <x-icon name="house"></x-icon>
          <span>返回</span>
        </div>
        <ul class="flex gc-1 h-100 x-button">
          <li class="px-2">矩形</li>
        </ul>
      </div>

      <div class="flex-1 flex justify-between">
        <div>
          <x-icon name="pen" class="mr-1" size="14px"></x-icon>
          <span>中间模板标题</span>
        </div>
        <div>右侧工具栏</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.layout-header {
  line-height: 48px;
  height: 48px;
  padding: 0 var(--module-gap-normal);
  background-color: #333;
  color: white;
  ul {
    line-height: 48px;
    height: 48px;
    li {
    }
  }
}
</style>
