<template>
  <x-collapse expand :title="t['私有配置']">
    <a-space fill direction="vertical">
      <a-space class="flex justify-between px-16" fill>
        <div class="text-12 text-999 text-nowrap">{{ t['背景颜色'] }}</div>
        <!-- <a-select
          :field-names="{ label: 'title' }"
          :options="colorList"
          v-model="currentShape.bgcolor"
          style="width: 120px"
          size="mini"
        ></a-select> -->

        <color-picker v-model="currentShape.bgcolor"></color-picker>
      </a-space>
      <a-space class="flex justify-between px-16" fill>
        <div class="text-12 text-999 text-nowrap">{{ t['边框颜色'] }}</div>
        <color-picker v-model="currentShape.borderColor"></color-picker>
      </a-space>
    </a-space>
  </x-collapse>
</template>

<script setup lang="ts">
  import { currentShape } from '@/data/bus/shapes';
  import translate from '@/hook/useTranslate';
  import XCollapse from '@/components/collapse/index.vue';
  import ColorPicker from '../../components/color-picker/ColorPicker.vue';

  const t = translate('模板模块');
</script>

<style lang="scss" scoped></style>
