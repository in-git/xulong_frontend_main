<template>
  <div>
    <x-collapse expand title="专有配置">
      <x-list-item class="px-2">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">文字</div>
          <div>
            <input
              @change="changeText"
              v-model.number.lazy="currentShape.qrconfig.text"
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
              v-model.number="currentShape.qrconfig.size"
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
              v-model:value="currentShape.qrconfig.bgcolor"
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
              v-model:value="currentShape.qrconfig.textColor"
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
import { unredo } from "@/store/undo.redo";

const bgColor = async (color: string) => {
  currentShape.value.qrconfig.bgcolor = color;
  var qrimage = await previewBarCode(currentShape.value.qrconfig);
  currentShape.value.src = qrimage.data;
  unredo.save()
};
const textColor = async (color: string) => {
  currentShape.value.qrconfig.textColor = color;
  var qrimage = await previewBarCode(currentShape.value.qrconfig);
  currentShape.value.src = qrimage.data;
  unredo.save()
};
async function changeSize() {
  var size = currentShape.value.qrconfig.size;
  currentShape.value.w = size;
  currentShape.value.h = size;
  var qrimage = await previewBarCode(currentShape.value.qrconfig);
  currentShape.value.src = qrimage.data;
  unredo.save()
}
async function changeText() {
  var qrimage = await previewBarCode(currentShape.value.qrconfig);
  currentShape.value.src = qrimage.data;
  unredo.save()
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
