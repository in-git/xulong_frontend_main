<template>
  <x-drag
    class="dynamic-text"
    title="动态字段"
    v-if="dynamicShapeConfig"
    @onClose="dynamicShapeConfig = false"
  >
    <DynamicShapeContainer />
  </x-drag>
</template>

<script setup lang="ts">
import { listField } from "@/api/service/goods/goods/goods";
import DynamicShapeContainer from "@/views/paint/modules/sidebar/DynamicShapeContainer.vue";
import {
  createDynamicBarcode,
  createDynamicImage,
  createDynamicQrcode,
  createDynamicText,
} from "@/store/events/shape.create";
import { onMounted, ref } from "vue";
import { dynamicShapeConfig } from ".";

const tab = ref(0);
const tabbar = ref([
  {
    title: "动态文字",
  },
  {
    title: "动态图片",
  },
]);
const dynamicImageList = ref([
  {
    text: "动态条形码",
    icon: "upc-scan",
    event() {
      createDynamicBarcode();
    },
  },
  {
    text: "动态二维码",
    icon: "qr-code",
    event() {
      createDynamicQrcode();
    },
  },
  {
    text: "动态图片",
    icon: "image-alt",
    event() {
      createDynamicImage();
    },
  },
]);

const filedList = ref([] as Array<any>);
onMounted(async () => {
  var fields = await listField();
  if (fields.code === 200) {
    filedList.value = fields.rows;
  }
});

/**
 * todo: 创建动态字段
 *
 * */
const createText = (item: any) => {
  createDynamicText(`{{${item.fieldName}}}`, item.fieldCode, item.fieldId);
};
</script>

<style lang="scss" scoped>
.dynamic-text {
  width: 300px;
  height: 400px;
  background-color: white;
  right: 20%;
  top: 40%;
  .text-button {
    border: 1px solid #eee;
  }
  ul.filed-list {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(80px, 1fr));
    li {
      text-align: center;
      line-height: $item-height;
      white-space: nowrap;
    }
  }
  .image-item {
    border: 1px solid transparent;
    padding: 8px;
    &:hover {
      border: 1px solid #eee;
    }
  }
}
</style>
