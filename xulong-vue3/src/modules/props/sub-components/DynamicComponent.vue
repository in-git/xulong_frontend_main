<template>
  <div>
    <component :is="currentComponent?.component"></component>
  </div>
</template>

<script setup lang="ts">
import { currentShape } from "@/store/static/shapes";
import { computed, markRaw, ref } from "vue";
import RectConfigVue from "./RectConfig.vue";
import TextConfig from "./TextConfig.vue";
import QrcodeConfig from "./QrcodeConfig.vue";
import BarcodeConfig from './BarcodeConfig.vue';
import ImageConfig from './ImageConfig.vue';

const component = ref();
const list = ref([
  {
    type: "rect",
    component: markRaw(RectConfigVue),
  },
  {
    type: "d-text",
    component: markRaw(TextConfig),
  },
  {
    type: "text",
    component: markRaw(TextConfig),
  },
  {
    type: "qrcode",
    component: markRaw(QrcodeConfig),
  },
  {
    type: "barcode",
    component: markRaw(BarcodeConfig),
  },
  {
    type: "image",
    component: markRaw(ImageConfig),
  },
]);
const currentComponent = computed(() => {
  return list.value.find((com) => {
    if (currentShape.value.type == com.type) {
      return com;
    }
  });
});
</script>

<style lang="scss" scoped></style>
