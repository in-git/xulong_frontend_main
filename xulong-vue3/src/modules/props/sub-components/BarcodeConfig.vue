<template>
  <div>
    <x-collapse expand title="专有配置">
      <x-list-item class="px-2">
        <div class="barcode-text flex justify-between">
          <div class="text-999 text-12">文字</div>
          <div>
            <input
              @change="changeText"
              v-model.number.lazy="currentShape.barcodeConfig.bartext"
              type="text"
            />
          </div>
        </div>
      </x-list-item>

      <x-list-item class="px-2">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">背景颜色</div>
          <div>
            <x-dropdown
              @onChange="changeBg"
              :list="colorList"
              v-model:value="currentShape.barcodeConfig.bgcolor"
            ></x-dropdown>
          </div>
        </div>
      </x-list-item>

      <x-list-item class="px-2">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">文本颜色</div>
          <div>
            <x-dropdown
              @onChange="changeTextColor"
              :list="colorList"
              v-model:value="currentShape.barcodeConfig.lineColor"
            ></x-dropdown>
          </div>
        </div>
      </x-list-item>

      <x-list-item>
        <x-checkbox
          @onChange="showText"
          title="显示文字"
          v-model:value="currentShape.barcodeConfig.showText"
        ></x-checkbox>
      </x-list-item>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { previewBarCode } from "@/api/service/utils";
import { colorList } from "@/store/static/selection";
import { currentShape } from "@/store/static/shapes";
async function changeText() {
  var barcode = await previewBarCode(currentShape.value.barcodeConfig);
  currentShape.value.src = barcode.data;
}
async function changeBg(color: string) {
  currentShape.value.barcodeConfig.bgcolor = color;
  var barcode = await previewBarCode(currentShape.value.barcodeConfig);
  currentShape.value.src = barcode.data;
}
async function changeTextColor(color: string) {
  currentShape.value.barcodeConfig.lineColor = color;
  var barcode = await previewBarCode(currentShape.value.barcodeConfig);
  currentShape.value.src = barcode.data;
}
async function showText(flag: any) {
  currentShape.value.barcodeConfig.showText = flag;
  var barcode = await previewBarCode(currentShape.value.barcodeConfig);
  console.log(barcode);

  currentShape.value.src = barcode.data;
}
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
