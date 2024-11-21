<template>
  <x-collapse expand :title="t['私有配置']">
    <a-form
      size="mini"
      :model="{}"
      :wrapper-col-props="{ span: 12, offset: 2 }"
      :label-col-props="{ span: 6 }"
    >
      <a-form-item v-if="currentShape.type !== 'd-barcode'" :label="t['文字']">
        <a-input v-model.lazy="currentShape.text" type="text" @change="onChange" />
      </a-form-item>
      <a-form-item :label="t['背景颜色']">
        <color-picker v-model="currentShape.bgcolor" @change="onChange"></color-picker>
      </a-form-item>
      <a-form-item :label="t['线条颜色']">
        <color-picker v-model="currentShape.textColor" @change="onChange"></color-picker>
      </a-form-item>
      <a-form-item :label="t['旋转']">
        <a-switch
          v-model="currentShape.rotate"
          checked-value="90"
          :checked-text="t['旋转']"
          :unchecked-text="t['正常']"
          unchecked-value="0"
          @change="rotate"
        ></a-switch>
      </a-form-item>

      <a-form-item :label="t['类型']">
        <a-select :options="typeOptions" v-model="currentShape.encoding"> </a-select>
      </a-form-item>
    </a-form>
  </x-collapse>
</template>

<script setup lang="ts">
import { previewBarCode } from "@/api/service/utils";
import XCollapse from "@/components/collapse/index.vue";
import { currentShape } from "@/data/bus/shapes";

const t = translate("模板模块");

const onChange = async () => {
  const barcode = await previewBarCode({
    bgcolor: currentShape.value.bgcolor,
    showText: currentShape.value.showText,
    text: currentShape.value.text,
    textColor: currentShape.value.textColor,
    w: currentShape.value.w,
    h: currentShape.value.h,
    margin: currentShape.value.margin,
    rotate: currentShape.value.rotate
  });
  currentShape.value.src = barcode.data;
};

const typeOptions = [
  {
    label: "CODE128",
    value: "CODE128"
  },
  {
    label: "EAN13",
    value: "EAN13"
  }
];
const rotate = () => {
  if (currentShape.value.rotate === "0") {
    const temp = JSON.stringify(currentShape.value.w);
    currentShape.value.w = Number(JSON.stringify(currentShape.value.h));
    currentShape.value.h = Number(temp);
  } else {
    const temp = JSON.stringify(currentShape.value.h);
    currentShape.value.h = Number(JSON.stringify(currentShape.value.w));
    currentShape.value.w = Number(temp);
  }
  onChange();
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
:deep(.arco-form-item) {
  display: flex;
}
</style>
