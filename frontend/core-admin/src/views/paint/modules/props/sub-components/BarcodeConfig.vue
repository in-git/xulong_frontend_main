<template>
  <div>
    <x-collapse expand :title="t['私有配置']">
      <div class="flex flex-col gr-8">
        <a-row v-if="currentShape.type !== 'd-barcode'">
          <a-col :span="12">
            <span class="text-999 text-12">
              {{ t["文字"] }}
            </span>
          </a-col>
          <a-col :span="12">
            <a-input v-model.lazy="currentShape.text" type="text" @change="changeText" />
          </a-col>
        </a-row>
        <!--  -->
        <a-row>
          <a-col :span="12">
            <div class="text-999 text-12">{{ t["背景颜色"] }}</div>
          </a-col>

          <a-col :span="12">
            <color-picker
              v-model="currentShape.bgcolor"
              style="width: 120px"
              @change="setBackgroundColor"
            ></color-picker>
          </a-col>
        </a-row>
        <!--  -->
        <a-row>
          <a-col :span="12">
            <div class="text-999 text-12">{{ t["线条颜色"] }}</div>
          </a-col>
          <a-col :span="12">
            <color-picker
              v-model="currentShape.textColor"
              style="width: 120px"
              @change="changeTextColor"
            ></color-picker>
          </a-col>
        </a-row>
        <!--  -->
        <a-row>
          <a-col :span="12">
            <div class="text-999 text-12">旋转</div>
          </a-col>
          <a-col :span="12">
            <a-switch
              v-model="currentShape.rotate"
              checked-value="90"
              checked-text="旋转"
              unchecked-text="正常"
              unchecked-value="0"
            ></a-switch>
          </a-col>
        </a-row>
      </div>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { previewBarCode } from "@/api/service/utils";
import XCollapse from "@/components/collapse/index.vue";
import { currentShape } from "@/data/bus/shapes";
import translate from "@/hook/useTranslate";
import ColorPicker from "../../components/color-picker/ColorPicker.vue";

const t = translate("模板模块");

/**
 * 注释: 统一访问
 *
 * */
const preview = async () => {
  return previewBarCode({
    bgcolor: currentShape.value.bgcolor,
    showText: currentShape.value.showText,
    text: currentShape.value.text,
    textColor: currentShape.value.textColor,
    w: currentShape.value.w,
    h: currentShape.value.h,
    margin: currentShape.value.margin
  });
};
async function changeText() {
  const barcode = await preview();
  currentShape.value.src = barcode.data;
  currentShape.value.lockAspectRatio = true;
}

async function changeTextColor(color: any) {
  currentShape.value.textColor = color;
  const barcode = await preview();
  currentShape.value.src = barcode.data;
  currentShape.value.lockAspectRatio = true;
}

const setBackgroundColor = async (color: any) => {
  currentShape.value.bgcolor = color;
  const barcode = await preview();
  currentShape.value.src = barcode.data;
  currentShape.value.lockAspectRatio = true;
};
</script>

<style lang="scss" scoped>
.text {
  input {
    border: 1px solid #eee;
    text-align: center;
    line-height: 24px;
    width: 100px;
    padding: 0;
  }
}
</style>
