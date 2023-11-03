<template>
  <div v-if="currentShape.id" class="px-16 overflow">
    <!-- 多选对齐 -->
    <!-- 动态组件 -->
    <DynamicComponent />
    <Selection v-if="mode" />
    <div v-else>
      <x-collapse :title="t['基本配置']" :expand="true">
        <BaseInfo />
      </x-collapse>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { currentShape, dragBoxConfig } from '@/data/bus/shapes';
  import { computed } from 'vue';
  import translate from '@/hook/useTranslate';
  import XCollapse from '@/components/collapse/index.vue';
  import BaseInfo from './sub-components/BaseInfo.vue';
  import DynamicComponent from './sub-components/DynamicComponent.vue';
  import Selection from './selection/SelectionConfig.vue';

  const t = translate('模板模块');

  const mode = computed(() => {
    return dragBoxConfig.value.show;
  });
</script>

<style lang="scss" scoped>
  .overflow {
    max-height: 860px;
    overflow-y: auto;
  }
</style>
