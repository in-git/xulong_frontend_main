<template>
  <div>
    <x-collapse expand :title="t['私有配置']">
      <a-space fill direction="vertical">
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">{{ t["文字"] }}</div>
          <a-input
            v-model="currentShape.text"
            style="width: 120px"
            size="mini"
            @change="changeText"
          ></a-input>
        </a-space>
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">{{ t["大小"] }}</div>
          <a-input-number
            :options="colorList"
            v-model="currentShape.size"
            style="width: 120px"
            size="mini"
          ></a-input-number>
        </a-space>
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">{{ t["背景颜色"] }}</div>
          <a-select
            :field-names="{ label: 'title' }"
            :options="colorList"
            v-model="currentShape.bgcolor"
            @change="setbackgroundColor"
            style="width: 120px"
            size="mini"
          ></a-select>
        </a-space>
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">{{ t["线条颜色"] }}</div>
          <a-select
            :field-names="{ label: 'title' }"
            :options="colorList"
            v-model="currentShape.textColor"
            @change="setLineColor"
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
import translate from "@/hook/useTranslate";
import { watch } from "vue";

const t = translate("模板模块");
const setbackgroundColor = async (color: any) => {
  currentShape.value.bgcolor = color;
  var qrimage = await preview();
  currentShape.value.src = qrimage.data;
};

const setLineColor = async (color: any) => {
  currentShape.value.textColor = color;
  var qrimage = await preview();
  currentShape.value.src = qrimage.data;
};
async function changeText() {
  var qrimage = await preview();
  currentShape.value.src = qrimage.data;
}

const preview = async () => {
  return await previewQrCode({
    text: currentShape.value.text,
    /* 二维码的大小 */
    size: currentShape.value.size,
    bgcolor: currentShape.value.bgcolor,
    textColor: currentShape.value.textColor,
    margin: 0,
  });
};

watch(
  currentShape,
  () => {
    const { type,w,h } = currentShape.value;
    if(type==='d-qrcode'||type==='qrcode'){
      currentShape.value.size = (w + h) / 2;
    }

  },
  {
    immediate: true,
    deep: true,
  }
);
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
