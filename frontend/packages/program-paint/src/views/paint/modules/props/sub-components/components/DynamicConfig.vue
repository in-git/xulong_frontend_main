<template>
  <a-card size="small" class="dynamic-config" :body-style="{ padding: '10px' }">
    <div class="flex flex-col gr-2">
      <div>{{ t['小数'] }}</div>
      <div class="w-100 flex justify-between">
        <div class="text-12 title text-nowrap text-999">{{ t['对齐'] }}</div>

        <div>
          <a-radio-group
            v-model="currentShape.decimal.align"
            type="button"
            size="mini"
          >
            <a-radio value="superscript">{{ t['上标'] }}</a-radio>
            <a-radio value="normal">{{ t['正常'] }}</a-radio>
            <a-radio value="subscript">{{ t['下标'] }}</a-radio>
          </a-radio-group>
        </div>
      </div>

      <div class="w-100 flex justify-between">
        <div class="text-12 title text-nowrap text-999">
          {{ t['字体大小'] }}
        </div>
        <a-input-number
          v-model="currentShape.decimal.fontSize"
          size="mini"
          style="width: 100px"
          :min="12"
        ></a-input-number>
      </div>

      <div class="w-100 flex justify-between">
        <div class="text-12 title text-nowrap text-999">显示小数点</div>
        <a-switch
          v-model="currentShape.decimal.includeDecimal"
          size="small"
        ></a-switch>
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
  import { currentShape } from '@/data/bus/shapes';
  import translate from '@/hook/useTranslate';

  const t = translate('模板模块');
</script>

<style lang="scss" scoped>
  .dynamic-config {
    white-space: nowrap;
    .title {
      width: 80px;
    }
  }
</style>
