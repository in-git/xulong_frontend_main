<template>
  <div class="qrcode" v-if="currentComponent">
    <a-card title="Qrcode config">
      <a-flex justify="space-between">
        <div>Text</div>
        <a-input
          @change="resetImage"
          v-model:value.lazy="currentComponent.text"
          style="width: 120px"
          :disabled="currentComponent.type === 'd-barcode'"
        />
      </a-flex>
      <a-divider class="my-8" />
      <a-flex justify="space-between">
        <div>Background</div>
        <ColorPicker @change="resetImage" v-model="currentComponent.backgroundColor" />
      </a-flex>
      <a-divider class="my-8" />
      <a-flex justify="space-between">
        <div>Line color</div>
        <ColorPicker @change="resetImage" v-model="currentComponent.textColor" />
      </a-flex>
      <template v-if="currentComponent.type === 'barcode'">
        <a-divider />
        <a-flex>
          <a-button @click="resetImage" block type="primary" :loading="!currentComponent.src">
            Redraw
          </a-button>
        </a-flex>
      </template>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { previewBarCode } from '@/api/utils/image';
import ColorPicker from '@/views/components/color-picker/ColorPicker.vue';
import { currentComponent } from '@/views/painter/data/components';
import { addToHistory } from '@/views/painter/data/redo';

const resetImage = async () => {
  if (!currentComponent.value || currentComponent.value.type === 'd-barcode') return;
  const { data } = await previewBarCode({
    bgcolor: currentComponent.value.backgroundColor || '',
    text: currentComponent.value.text || 1000,
    textColor: currentComponent.value.textColor,
    margin: 0,
    showText: false,
    w: currentComponent.value.w,
    h: currentComponent.value.h,
  });
  currentComponent.value.src = data.data;
  addToHistory('Reset barcode config');
};
</script>

<style lang="scss" scoped></style>
