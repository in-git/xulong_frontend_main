<template>
  <div class="preview-container flex justify-center items-center">
    <div class="preview flex flex-col">
      <div data-drag class="flex justify-between items-center header px-4">
        <div class="text-bold">{{ t('预览') }}</div>
        <a-button @click="showPreview = false">
          <CloseOutlined />
        </a-button>
      </div>
      <div class="h-full flex">
        <div class="h-full border-right">
          <goods-list></goods-list>
        </div>
        <preview-content />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { showPreview } from './bus';
import GoodsList from '../modules/preview/GoodsList.vue';
import PreviewContent from '../modules/preview/PreviewContent.vue';
import { CloseOutlined } from '@ant-design/icons-vue';

const { t } = useI18n();
</script>

<style lang="scss" scoped>
.preview-container {
  position: fixed;
  width: 100vw;
  height: 100vh;
  z-index: 1000;

  pointer-events: none;
  top: 0;
  left: 0;
  .header {
    background-color: #333;
    border-bottom: 1px solid #eee;
    line-height: 42px;
    color: white;
  }
  .border-right {
    border-right: 1px solid #eee;
  }
}
.preview {
  pointer-events: initial;
  overflow: hidden;
  position: absolute;
  width: 800px;
  height: 600px;
  border: 1px solid #eee;
  background-color: #f8f8f8;
  z-index: 60;
  border-radius: var(--border-radius);
  box-shadow: 0 0 25px #8080801a;
}
</style>
