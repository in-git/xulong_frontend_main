<template>
  <div class="preview-container flex flex-s">
    <div v-draggable="true" class="preview flex flex-col">
      <div data-drag class="flex justify-between align-center header px-16">
        <div class="text-bold">{{ t['预览'] }}</div>
        <a-button size="mini" shape="circle" @click="showPreview = false">
          <icon-close />
        </a-button>
      </div>
      <div class="h-100 flex">
        <div class="h-100 border-right">
          <goods-list></goods-list>
        </div>
        <preview-content />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import GoodsList from '@/views/paint/modules/preview/GoodsList.vue';
  import PreviewContent from '@/views/paint/modules/preview/PreviewContent.vue';
  import translate from '@/hook/useTranslate';
  import { showPreview } from './bus';

  const t = translate('模板模块');
</script>

<style lang="scss" scoped>
  .preview-container {
    position: fixed;
    width: 100vw;
    height: 100vh;
    z-index: 50;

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
    border-radius: $radius-small;
    box-shadow: 0 0 25px #8080801a;
  }
</style>
