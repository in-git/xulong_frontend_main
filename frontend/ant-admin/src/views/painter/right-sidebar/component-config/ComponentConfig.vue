<template>
  <div class="mt-8">
    <BaseConfig />

    <template v-if="currentComponent">
      <template v-if="currentComponent.type?.includes('text')">
        <TextVue></TextVue>
      </template>
      <template v-else-if="currentComponent.type === 'rect'">
        <RectVue></RectVue>
      </template>
      <template v-else-if="currentComponent.type?.includes('qrcode')">
        <QrcodeVue></QrcodeVue>
      </template>
      <template v-else-if="currentComponent.type?.includes('barcode')">
        <BarcodeVue></BarcodeVue>
      </template>
      <template v-else-if="currentComponent.type?.includes('video')">
        <VideoVue></VideoVue>
      </template>
    </template>
  </div>
</template>

<script setup lang="ts">
import { currentComponent } from '../../data/components';
import BaseConfig from './BaseConfig.vue';
import BarcodeVue from './barcode/Barcode.vue';
import QrcodeVue from './qrcode/Qrcode.vue';
import RectVue from './rect/Rect.vue';
import TextVue from './text/Text.vue';
import VideoVue from './video/Video.vue';
</script>

<style lang="scss" scoped></style>
