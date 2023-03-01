<template>
  <div>
    <x-collapse expand title="专有配置">
      <x-list-item class="px-2">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">文字</div>
          <div>
            <input
              @change="changeText"
              v-model.number.lazy="currentShape.qrConfig.text"
              type="text"
            />
          </div>
        </div>
      </x-list-item>
      <x-list-item class="px-2">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">尺寸</div>
          <div>
            <input
              @change="changeSize"
              v-model.number="currentShape.qrConfig.size"
              type="number"
            />
          </div>
        </div>
      </x-list-item>
      <x-list-item class="px-2">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">背景颜色</div>
          <div>
            <x-dropdown
              @onChange="bgColor"
              :list="colorList"
              v-model:value="currentShape.qrConfig.bgcolor"
            ></x-dropdown>
          </div>
        </div>
      </x-list-item>
      <x-list-item class="px-2">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">文本颜色</div>
          <div>
            <x-dropdown
              @onChange="textColor"
              :list="colorList"
              v-model:value="currentShape.qrConfig.textColor"
            ></x-dropdown>
          </div>
        </div>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { previewBarCode } from "@/api/service/utils";
import { colorList } from "@/store/static/selection";
import { currentShape } from "@/store/static/shapes";

const bgColor = async (color: string) => {
  currentShape.value.qrConfig.bgcolor = color;
  var qrimage = await previewBarCode(currentShape.value.qrConfig);
  currentShape.value.src = qrimage.data;
};
const textColor = async (color: string) => {
  currentShape.value.qrConfig.textColor = color;
  var qrimage = await previewBarCode(currentShape.value.qrConfig);
  currentShape.value.src = qrimage.data;
};
async function changeSize() {
  var size = currentShape.value.qrConfig.size;
  currentShape.value.w = size;
  currentShape.value.h = size;
  var qrimage = await previewBarCode(currentShape.value.qrConfig);
  currentShape.value.src = qrimage.data;
}
async function changeText() {
  var qrimage = await previewBarCode(currentShape.value.qrConfig);
  currentShape.value.src = qrimage.data;
}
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
