<template>
  <div>
    <x-collapse expand title="私有配置">
      <a-space fill direction="vertical">
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">文字</div>
          <a-input
            :options="colorList"
            v-model="currentShape.text"
            style="width: 120px"
            size="mini"
          ></a-input>
        </a-space>
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">尺寸</div>
          <a-input-number
            :options="colorList"
            v-model="currentShape.size"
            style="width: 120px"
            size="mini"
          ></a-input-number>
        </a-space>
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">背景颜色</div>
          <a-select
            :field-names="{ label: 'title' }"
            :options="colorList"
            v-model="currentShape.bgcolor"
            style="width: 120px"
            size="mini"
          ></a-select>
        </a-space>
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">文本颜色</div>
          <a-select
            :field-names="{ label: 'title' }"
            :options="colorList"
            v-model="currentShape.textColor"
            style="width: 120px"
            size="mini"
          ></a-select>
        </a-space>
      </a-space>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { previewQrCode } from "@/api/service/utils";
import { colorList } from "@/data/system/selection";
import { currentShape } from "@/data/bus/shapes";

const bgColor = async (color: string) => {
  currentShape.value.bgcolor = color;
  var qrimage = await preview();
  currentShape.value.src = qrimage.data;
};
const textColor = async (color: string) => {
  currentShape.value.textColor = color;
  var qrimage = await preview();
  currentShape.value.src = qrimage.data;
};
async function changeSize() {
  var size = currentShape.value.size;
  currentShape.value.w = size;
  currentShape.value.h = size;
}
async function changeText() {
  var qrimage = await preview();
  currentShape.value.src = qrimage.data;
}

const preview = async () => {
  return await previewQrCode({
    text: "",
    /* 二维码的大小 */
    size: currentShape.value.size,
    bgcolor: currentShape.value.bgcolor,
    textColor: currentShape.value.textColor,
    margin: 0,
  });
};
</script>

<style lang="scss" scoped>
.qrcode-text {
  input {
    border: 1px solid #eee;
    text-align: center;
    line-height: 24px;
    width: 100px;
    padding: 0;
  }
}
</style>
