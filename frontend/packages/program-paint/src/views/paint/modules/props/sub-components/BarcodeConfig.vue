<template>
  <div>
    <x-collapse expand :title="t['私有配置']">
      <x-list-item class="px-16">
        <div class="barcode-text flex justify-between">
          <div class="text-999 text-12">{{ t['文字'] }}</div>
          <div>
            <a-input
              v-model.lazy="currentShape.text"
              style="width: 120px"
              type="text"
              size="mini"
              @change="changeText"
            />
          </div>
        </div>
      </x-list-item>

      <x-list-item class="px-16">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">{{ t['背景颜色'] }}</div>
          <color-picker
            v-model="currentShape.bgcolor"
            style="width: 120px"
            @change="setBackgroundColor"
          ></color-picker>
        </div>
      </x-list-item>

      <x-list-item class="px-16">
        <div class="qrcode-text flex justify-between">
          <div class="text-999 text-12">{{ t['线条颜色'] }}</div>
          <color-picker
            v-model="currentShape.textColor"
            style="width: 120px"
            @change="changeTextColor"
          ></color-picker>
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
  import { previewBarCode } from '@/api/service/utils';
  import { currentShape } from '@/data/bus/shapes';
  import translate from '@/hook/useTranslate';
  import ColorPicker from '../../components/color-picker/ColorPicker.vue';

  const t = translate('模板模块');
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
      margin: currentShape.value.margin,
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
  async function showText(flag: any) {
    currentShape.value.showText = flag;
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
