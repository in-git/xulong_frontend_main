<template>
  <a-card size="small" class="dynamic-config" :body-style="{ padding: '10px' }">
    <div>{{ t["小数"] }}</div>
    <div class="w-100 flex my-8 justify-between">
      <div class="text-12 title text-nowrap text-999">{{ t["对齐"] }}</div>

      <div>
        <a-radio-group
          type="button"
          size="mini"
          v-model="currentShape.decimal.align"
        >
          <a-radio value="superscript">{{ t["上标"] }}</a-radio>
          <a-radio value="subscript">{{ t["下标"] }}</a-radio>
        </a-radio-group>
      </div>
    </div>

    <!-- <div class="w-100 flex  justify-between">
      <div class="text-12 title text-nowrap text-999">字体大小</div>
      <a-input-number
        size="mini"
        :min="12"
        v-model="currentShape.decimal.fontSize"
        style="width: 100px;"
      ></a-input-number>
    </div> -->
  </a-card>
</template>

<script setup lang="ts">
import { currentShape } from "@/data/bus/shapes";
import translate from "@/hook/useTranslate";
const t = translate("模板模块");
</script>

<style lang="scss" scoped>
.dynamic-config {
  white-space: nowrap;
  .title {
    width: 80px;
  }
}
.config {
  padding: 4px;
  background-color: #f6f4f8;
  width: 100%;
}
.text-format-active {
  color: var(--primary);
}
</style>
