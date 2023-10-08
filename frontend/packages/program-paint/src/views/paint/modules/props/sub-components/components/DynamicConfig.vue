<template>
  <a-card size="small" class="dynamic-config" :body-style="{ padding: '10px' }">
    <div class="flex flex-col gr-2">
      <div>{{ t["小数"] }}</div>
      <div class="w-100 flex justify-between">
        <div class="text-12 title text-nowrap text-999">{{ t["对齐"] }}</div>

        <div>
          <a-radio-group
            type="button"
            size="mini"
            v-model="currentShape.decimal.align"
          >
            <a-radio value="superscript">{{ t["上标"] }}</a-radio>
            <a-radio value="normal">{{ t["正常"] }}</a-radio>
            <a-radio value="subscript">{{ t["下标"] }}</a-radio>
          </a-radio-group>
        </div>
      </div>

      <div class="w-100 flex justify-between">
        <div class="text-12 title text-nowrap text-999">
          {{ t["字体大小"] }}
        </div>
        <a-select
          size="mini"
          v-model="currentShape.decimal.fontSize"
          style="width: 100px"
          :options="sizeOptions"
          :disabled="true"
        ></a-select>
      </div>

      <div class="w-100 flex justify-between">
        <div class="text-12 title text-nowrap text-999">{{ t["小数点"] }}</div>
        <a-switch
          :disabled="true"
          size="small"
          v-model="currentShape.decimal.includeDecimal"
        ></a-switch>
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import { currentShape } from "@/data/bus/shapes";
import translate from "@/hook/useTranslate";
const t = translate("模板模块");

const sizeOptions = [
  {
    label: "1/2",
    value: 0.5,
  },
  {
    label: "1/4",
    value: 0.25,
  },
  {
    label: "1/8",
    value: 0.125,
  },
];
</script>

<style lang="scss" scoped>
.dynamic-config {
  white-space: nowrap;
  .title {
    width: 80px;
  }
}
</style>
