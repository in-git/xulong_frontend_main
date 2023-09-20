<template>
  <div class="flex dynamic-config gr-4 flex-col">
    <a-radio-group type="button" v-model="type">
      <a-radio value="prefix">整数</a-radio>
      <a-radio value="suffix">小数</a-radio>
    </a-radio-group>

    <div class="content">
      <div class="w-100 flex align-center mb-4">
        <div class="text-12 title text-nowrap text-999">对齐</div>
        <ul class="flex gc-2 config">
          <li
            v-for="(item, key) in textFormats"
            :key="key"
            class="flex-1 text-center"
            @click="currentShape[type].align = item.value"
            :class="{
              'text-format-active': currentShape[type].align === item.value,
            }"
          >
            {{ item.label }}
          </li>
        </ul>
      </div>
      <div class="w-100 flex align-center">
        <div class="text-12 title text-nowrap text-999">字体大小</div>
        <a-input-number
          size="mini"
          v-model="currentShape[type].fontSize"
        ></a-input-number>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
const type = ref("prefix");

const textFormats = [
  {
    label: "上标",
    value: "superscript",
  },
  {
    label: "正常",
    value: "normal",
  },
  {
    label: "下标",
    value: "subscript",
  },
];

import { currentShape } from "@/data/bus/shapes";
console.log(currentShape.value);

import { ref } from "vue";
</script>

<style lang="scss" scoped>
.dynamic-config {
  * {
    font-size: 12px;
  }
  border: 1px solid #eee;
  padding: 4px;
  border-radius: 2px;
  .title {
    width: 80px;
  }
}
.config {
  padding: 4px;
  background-color: #f6f4f8;
  width: 100%;
}
.content {

}
.text-format-active {
  color: var(--primary);
}
</style>
