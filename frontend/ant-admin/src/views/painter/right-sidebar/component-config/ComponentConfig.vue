<template>
  <div class="mt-8">
    <a-card title="Base Config" v-if="currentComponent" class="mb-8">
      <a-flex :gap="8">
        <div class="flex gc-8 align-center">
          <label for="x">X:</label>
          <input id="x" inputmode="numeric" v-model="currentComponent.x" type="number" />
        </div>
        <div class="flex gc-8 align-center">
          <label for="y">Y:</label>
          <input id="y" inputmode="numeric" v-model="currentComponent.y" type="number" />
        </div>
        <div class="flex gc-8 align-center">
          <label for="w">W:</label>
          <input id="w" inputmode="numeric" v-model="currentComponent.w" type="number" />
        </div>
        <div class="flex gc-8 align-center">
          <label for="h">H:</label>
          <input id="h" inputmode="numeric" v-model="currentComponent.h" type="number" />
        </div>
      </a-flex>
      <a-divider class="my-12"></a-divider>
      <a-flex wrap="wrap">
        <a-checkbox v-model:checked="currentComponent.draggable">Draggable</a-checkbox>
        <a-checkbox v-model:checked="currentComponent.resizable">Resizable</a-checkbox>
        <a-checkbox v-model:checked="currentComponent.lockAspectRatio">
          Ratio of equality
        </a-checkbox>
        <a-checkbox v-model:checked="currentComponent.hasBorder">Border</a-checkbox>
      </a-flex>
      <!-- more -->
      <template #extra>
        <a-button type="link" @click="more = !more">
          <EllipsisOutlined />
        </a-button>
      </template>
      <Transition name="fade">
        <div v-if="more">
          <a-divider class="my-12">
            <span class="text-12 text-999">Border config</span>
          </a-divider>
          <a-flex justify="space-between">
            <div>Handles type</div>
            <a-segmented
              :options="handlesTypeOptions"
              v-model:value="store.$state.handleType"
            ></a-segmented>
          </a-flex>

          <a-divider class="my-12" />
          <a-flex justify="space-between">
            <div>Handles type</div>
            <a-slider
              style="width: 120px"
              :options="handlesTypeOptions"
              v-model:value="store.$state.handleSize"
              :max="20"
              :min="8"
            ></a-slider>
          </a-flex>
        </div>
      </Transition>
    </a-card>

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
import { usePainterStore } from '@/store/painter/painter';
import { currentComponent } from '../../data/components';
import BarcodeVue from './barcode/Barcode.vue';
import { handlesTypeOptions } from './data';
import QrcodeVue from './qrcode/Qrcode.vue';
import RectVue from './rect/Rect.vue';
import TextVue from './text/Text.vue';
import VideoVue from './video/Video.vue';
const more = ref(false);

const store = usePainterStore();
</script>

<style lang="scss" scoped>
label {
  color: #666;
}
input {
  width: 58px;
  outline: none;
  border: 1px solid #ddd;
  text-align: center;
  line-height: 20px;
}
</style>
