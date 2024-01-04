<template>
  <div>
    <x-collapse expand :title="t['私有配置']">
      <a-space fill direction="vertical">
        <a-space
          class="flex justify-between px-16"
          fill
          v-if="currentShape.type !== 'd-qrcode'"
        >
          <div class="text-12 text-999 text-nowrap">{{ t['文字'] }}</div>
          <a-input
            v-model="currentShape.text"
            style="width: 120px"
            @change="changeText"
          ></a-input>
        </a-space>
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">{{ t['大小'] }}</div>
          <a-input-number
            v-model="currentShape.size"
            :options="colorList"
            style="width: 120px"
          ></a-input-number>
        </a-space>
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">{{ t['背景颜色'] }}</div>
          <color-picker
            v-model="currentShape.bgcolor"
            style="width: 120px"
            @change="setbackgroundColor"
          ></color-picker>
        </a-space>
        <a-space class="flex justify-between px-16" fill>
          <div class="text-12 text-999 text-nowrap">{{ t['线条颜色'] }}</div>
          <color-picker
            v-model="currentShape.textColor"
            style="width: 120px"
            @change="setLineColor"
          ></color-picker>
        </a-space>
      </a-space>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
  import { previewQrCode } from '@/api/service/utils';
  import XCollapse from '@/components/collapse/index.vue';
  import { currentShape } from '@/data/bus/shapes';
  import { colorList } from '@/data/system/selection';
  import translate from '@/hook/useTranslate';
  import { watch } from 'vue';
  import ColorPicker from '../../components/color-picker/ColorPicker.vue';

  const t = translate('模板模块');

  const preview = async () => {
    return previewQrCode({
      text: currentShape.value.text,
      /* 二维码的大小 */
      size: currentShape.value.size,
      bgcolor: currentShape.value.bgcolor,
      textColor: currentShape.value.textColor,
      margin: 0,
    });
  };
  const setbackgroundColor = async (color: any) => {
    currentShape.value.bgcolor = color;
    const qrimage = await preview();
    currentShape.value.src = qrimage.data;
  };

  const setLineColor = async (color: any) => {
    currentShape.value.textColor = color;
    const qrimage = await preview();
    currentShape.value.src = qrimage.data;
  };
  async function changeText() {
    const qrimage = await preview();
    currentShape.value.src = qrimage.data;
  }

  watch(
    currentShape,
    () => {
      const { type, w, h } = currentShape.value;
      if (type === 'd-qrcode' || type === 'qrcode') {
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
