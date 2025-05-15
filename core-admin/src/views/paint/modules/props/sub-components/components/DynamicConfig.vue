<template>
  <a-card class="dynamic-config" :body-style="{ padding: '10px' }">
    <div class="flex flex-col gap-2">
      <div>{{ t["小数"] }}</div>
      <div class="w-full flex justify-between">
        <div class="text-[12px] title text-nowrap text-gray-500">{{ t["对齐"] }}</div>

        <div>
          <a-radio-group v-model="currentShape.decimal.align" type="button" size="mini">
            <a-radio value="superscript">{{ t["上标"] }}</a-radio>
            <a-radio value="normal">{{ t["正常"] }}</a-radio>
            <a-radio value="subscript">{{ t["下标"] }}</a-radio>
          </a-radio-group>
        </div>
      </div>

      <div class="w-full flex items-center gap-2">
        <div class="text-[12px] title text-nowrap text-gray-500">
          {{ t["字体大小"] }}
        </div>
        <a-input-number
          v-model="currentShape.decimal.fontSize"
          style="width: 100px"
          :min="12"
        ></a-input-number>
      </div>

      <div class="w-full flex items-center gap-2">
        <div class="text-[12px] title text-nowrap text-gray-500">{{ t["显示小数点"] }}</div>
        <a-switch v-model="currentShape.decimal.includeDecimal"></a-switch>
      </div>

      <div class="w-full flex items-center gap-2">
        <div class="text-[12px] title text-nowrap text-gray-500">{{ t["分隔符"] }}</div>
        <a-select size="mini" :options="formatOptions" v-model="currentShape.decimal.format">
        </a-select>
      </div>
      <div class="w-full flex items-center gap-2">
        <div class="text-[12px] title text-nowrap text-gray-500">{{ t["前缀"] }}</div>
        <a-select size="mini" :options="prefixOptions" v-model="currentShape.decimal.prefix">
        </a-select>
      </div>
    </div>
  </a-card>
</template>

<script setup lang="ts">
import { formatOptions, getFormatOptions, getPrefixOptions, prefixOptions } from "@/api/dict";
import { currentShape } from "@/data/bus/shapes";

const t = translate("模板模块");

onMounted(() => {
  getFormatOptions();
  getPrefixOptions();
});
</script>

<style lang="scss" scoped>
.dynamic-config {
  white-space: nowrap;

  .title {
    width: 80px;
  }
}
</style>
