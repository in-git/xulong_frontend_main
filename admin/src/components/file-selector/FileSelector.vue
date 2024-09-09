<template>
  <div class="file-selector fixed flex justify-center items-center">
    <a-card class="wrapper w-[80vw] h-[90vh]">
      <div class="flex justify-between items-center">
        <div class="text-[1.5rem] font-bold">选择文件</div>
        <div class="system__icon">
          <CloseOutlined />
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { CloseOutlined } from '@ant-design/icons-vue';

const visible = defineModel<boolean>('visible');
</script>

<style lang="scss" scoped>
.file-selector {
  width: 100vw;
  height: 100vh;
  top: 0;
  left: 0;
  z-index: 10000;
  background-color: var(--background-color);
}
</style>
