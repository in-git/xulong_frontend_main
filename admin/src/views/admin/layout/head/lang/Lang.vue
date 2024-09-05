<template>
  <div>
    <a-popover trigger="click">
      <div class="system__icon ">
        <GlobalOutlined />
        <DownOutlined class="text-[10px] ml-2" />
      </div>
      <template #content>
        <div class="drop-down w-[120px]">
          <a-menu>
            <a-menu-item v-for="item in langList" :key="item.key">
              {{ item.value }}
            </a-menu-item>
          </a-menu>
        </div>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import { langList } from '@/i18n'


</script>

<style lang="scss" scoped>
.drop-down {
  .ant-menu {
    border: none !important;
  }
}
</style>
