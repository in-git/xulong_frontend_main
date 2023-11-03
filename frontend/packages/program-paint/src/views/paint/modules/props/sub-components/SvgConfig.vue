<template>
  <x-collapse expand :title="t['私有配置']">
    <a-space fill direction="vertical">
      <a-space class="flex justify-between px-16" fill>
        <div class="text-12 text-999 text-nowrap">{{ t['线条颜色'] }}</div>
        <a-select
          v-model="currentShape.stroke"
          :field-names="{ label: 'title' }"
          :options="colorList"
          style="width: 120px"
          size="mini"
        ></a-select>
      </a-space>

      <a-space class="flex justify-between px-16" fill>
        <div class="text-12 text-999 text-nowrap">{{ t['背景颜色'] }}</div>
        <a-select
          v-model="currentShape.fill"
          :field-names="{ label: 'title' }"
          :options="colorList"
          style="width: 120px"
          size="mini"
        ></a-select>
      </a-space>
    </a-space>
  </x-collapse>
</template>

<script setup lang="ts">
  import { colorList } from '@/data/system/selection';
  import { currentShape } from '@/data/bus/shapes';
  import translate from '@/hook/useTranslate';
  import XCollapse from '@/components/collapse/index.vue';

  const t = translate('模板模块');
</script>

<style lang="scss" scoped></style>
