<template>
  <div>
    <x-collapse expand :title="t['私有配置']">
      <x-list-item class="px-16">
        <div class="barcode-text flex justify-between">
          <div class="text-999 text-12">{{ t["文字"] }}</div>
          <div>
            <a-input
              @change="changeText"
              style="width: 120px"
              v-model.lazy="currentShape.text"
              type="text"
              size="mini"
            />
          </div>
        </div>
      </x-list-item>

      <x-list-item class="px-16">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">{{ t["背景颜色"] }}</div>
          <div>
            <a-select
              size="mini"
              :options="colorList"
              v-model="currentShape.bgcolor"
              style="width: 120px"
              :field-names="{ label: 'title' }"
              @change="setBackgroundColor"
            ></a-select>
          </div>
        </div>
      </x-list-item>

      <x-list-item class="px-16">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">{{ t["线条颜色"] }}</div>
          <div>
            <a-select
              size="mini"
              :options="colorList"
              v-model="currentShape.textColor"
              style="width: 120px"
              :field-names="{ label: 'title' }"
              @change="changeTextColor"
            ></a-select>
          </div>
        </div>
      </x-list-item>

      <!-- <x-list-item class="px-16">
        <div class="qrcode-text flex justify-between align-center">
          <div class="text-999 text-12">{{ t["显示文字"] }}</div>
          <a-switch
            size="small"
            v-model="currentShape.showText"
            @change="showText"
          ></a-switch>
        </div>
      </x-list-item> -->
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { previewBarCode } from "@/api/service/utils";
import { colorList } from "@/data/system/selection";
import { currentShape } from "@/data/bus/shapes";
import translate from "@/hook/useTranslate";

const t = translate("模板模块");

async function changeText() {
  var barcode = await preview();
  currentShape.value.src = barcode.data;
  currentShape.value.lockAspectRatio = true;
}

async function changeTextColor(color: any) {
  currentShape.value.textColor = color;
  var barcode = await preview();
  currentShape.value.src = barcode.data;
  currentShape.value.lockAspectRatio = true;
}
async function showText(flag: any) {
  currentShape.value.showText = flag;
  var barcode = await preview();
  currentShape.value.src = barcode.data;
  currentShape.value.lockAspectRatio = true;
}
/**
 * todo:
 *
 * */
const setBackgroundColor = async (color: any) => {
  currentShape.value.bgcolor = color;
  var barcode = await preview();
  currentShape.value.src = barcode.data;
  currentShape.value.lockAspectRatio = true;
};
/**
 * todo: 统一访问
 *
 * */
const preview = async () => {
  return await previewBarCode({
    bgcolor: currentShape.value.bgcolor,
    showText: currentShape.value.showText,
    text: currentShape.value.text,
    textColor: currentShape.value.textColor,
    w: currentShape.value.w,
    h: currentShape.value.h,
    margin: currentShape.value.margin,
  });
};
</script>

<style lang="scss" scoped>
.barcode-text {
  input {
    border: 1px solid #eee;
    text-align: center;
    line-height: 24px;
    width: 100px;
    padding: 0;
  }
}
</style>
