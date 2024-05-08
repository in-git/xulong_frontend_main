<template>
  <div class="decimals mt-8">
    <a-card title="Decimals" v-if="currentComponent">
      <template #extra>
        <a-switch v-model:checked="currentComponent.decimal.hasDecimal"></a-switch>
      </template>
      <template v-if="currentComponent.decimal.hasDecimal">
        <div class="flex flex-col gr-16">
          <!--  -->
          <div class="flex justify-between">
            <div>Align</div>
            <a-segmented
              :options="alignOptions"
              v-model:value="currentComponent.decimal.align"
            ></a-segmented>
          </div>
          <!--  -->
          <div class="flex justify-between align-center">
            <div>Font size</div>
            <a-input-number
              v-model:value="currentComponent.decimal.fontSize"
              style="width: 200px"
              :min="12"
              :max="100"
            ></a-input-number>
          </div>
          <div class="flex justify-between align-center">
            <div>Display decimal point</div>
            <a-switch v-model:checked="currentComponent.decimal.includeDecimal"></a-switch>
          </div>
        </div>
      </template>
      <a-empty v-else description="This configuration is not used"></a-empty>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { currentComponent } from '@/views/painter/data/components';

const alignOptions = [
  {
    label: 'Superscript',
    value: 'superscript',
  },
  {
    label: 'Normal',
    value: 'normal',
  },
  {
    label: 'Subscript',
    value: 'subscript',
  },
];
</script>

<style lang="scss" scoped></style>
