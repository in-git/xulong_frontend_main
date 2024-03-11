<template>
  <div class="qrcode" v-if="currentComponent">
    <a-card title="Qrcode config">
      <a-flex justify="space-between">
        <div>Text</div>
        <a-input
          v-model:value="currentComponent.text"
          style="width: 120px"
          :disabled="currentComponent.type === 'd-qrcode'"
        />
      </a-flex>
      <a-divider class="my-12" />
      <a-flex justify="space-between">
        <div>Background</div>
        <ColorPicker @change="getBarcode" v-model="currentComponent.backgroundColor" />
      </a-flex>
      <a-divider class="my-12" />
      <a-flex justify="space-between">
        <div>Line color</div>
        <ColorPicker @change="getBarcode" v-model="currentComponent.textColor" />
      </a-flex>
      <template v-if="currentComponent.type === 'qrcode'">
        <a-divider />
        <a-flex>
          <a-button @click="getBarcode" block type="primary" :loading="loading">Redraw</a-button>
        </a-flex>
      </template>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { previewQrCode } from '@/api/utils/image';
import ColorPicker from '@/views/components/color-picker/ColorPicker.vue';
import { currentComponent } from '@/views/painter/data/components';
import { addToHistory } from '@/views/painter/data/redo';
import { COLOR } from '@/views/painter/types/enum';
const loading = ref(false);
const getBarcode = async () => {
  if (!currentComponent.value || currentComponent.value.type === 'd-qrcode') return;
  currentComponent.value.src = '';
  loading.value = true;
  const { data } = await previewQrCode({
    bgcolor: currentComponent.value.backgroundColor || COLOR.BLACK,
    text: currentComponent.value.text,
    textColor: currentComponent.value.textColor,
    margin: 0,
    size: (currentComponent.value.w + currentComponent.value.h) / 2,
  });
  currentComponent.value.src = data.data;
  loading.value = false;
  addToHistory('Reset qrcode config');
};
</script>

<style lang="scss" scoped></style>
