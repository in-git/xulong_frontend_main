<template>
  <div v-if="textPlugin" v-draggable="true" class="text-advance">
    <div class="flex flex-col h-100">
      <x-drag-header
        :title="t['高级配置']"
        icon="fonts"
        @onClose="textPlugin = false"
      ></x-drag-header>
      <!-- 当前是字体组件 -->
      <div
        v-if="currentShape.type == 'text' || currentShape.type == 'd-text'"
        class="type-content flex-1 h-100 p-2"
      >
        <div class="tab-content">
          <!-- 基础配置 -->
          <TextBaseConfig />
        </div>
      </div>
      <!-- 当前不是字体组件 -->
      <div v-else class="no-content flex-1 flex-s"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { currentShape } from '@/data/bus/shapes';
  import translate from '@/hook/useTranslate';
  import XDragHeader from '@/components/drag/header.vue';
  import { textPlugin } from '.';
  import TextBaseConfig from './text-advance/TextBaseConfig.vue';

  const t = translate('模板模块');
</script>

<style lang="scss" scoped>
  .text-advance {
    position: fixed;
    background-color: #333;
    width: 300px;
    top: calc(40% - 300px);
    right: 15%;
    border-radius: $radius-small;
    z-index: 40;
    font-size: 12px;
    box-shadow: 0 0 25px #80808065;
    height: 600px;

    .no-content {
      min-height: 200px;
      background-color: #eee;
    }

    .type-content {
      color: var(--color-text-1);
      background: var(--color-bg-3);
      min-height: 200px;
      .tab-content {
        height: calc(100% - 30px);
        overflow-y: auto;
      }
    }

    .header {
      border-bottom: 1px solid #999;
      color: white;
    }
  }
</style>
