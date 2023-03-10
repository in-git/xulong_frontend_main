<template>
  <div class="dynamic-text">
    <x-collapse expand title="静态字段" class="px-4">
      <ul class="static-list">
        <li
          v-for="item in allShapeNav"
          class="px-1 text-center cursor-pointer"
          v-tooltip.top="item.title"
          @click="selectNav(item)"
          @mouseenter="item.showSubItems = true"
          :key="item.title"
        >
          <!-- 底部导航 -->
          <x-icon :name="item.icon" size="20px"></x-icon>
          <div class="text-999 text-12">{{ item.title }}</div>
        </li>
      </ul>
    </x-collapse>
    <x-collapse expand title="动态字段" class="px-4">
      <x-tab v-model:index="tab" :data="tabbar">
        <div data-tab="1">
          <div class="p-2">
            <div class="text-999 mb-2 flex align-center">
              <x-icon name="list"></x-icon>
              <span class="text-12">商品字段列表</span>
            </div>
            <ul class="filed-list gc-2 gr-2">
              <li
                v-for="item in filedList"
                @click="createDText(item)"
                :key="item.fieldName"
              >
                <div class="text-button cursor-pointer text-12">
                  {{ item.fieldName }}
                </div>
              </li>
            </ul>
          </div>
        </div>
        <div data-tab="2">
          <div class="p-2 flex gc-4">
            <div
              class="image-item text-center cursor-pointer"
              v-for="(item, key) in dynamicImageList"
              @click="item.event"
              :key="key"
            >
              <x-icon :name="item.icon" size="24px"></x-icon>
              <div class="text-12 mt-2">{{ item.text }}</div>
            </div>
          </div>
        </div>
      </x-tab>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { listField } from "@/api/service/goods";
import { IShapeNavConfigProps } from "@/interface/shape/IShape";
import { IType } from "@/interface/shape/IStage";
import { mediaPlugin } from "@/plugins/media";
import {
  createBarcode,
  createDynamicBarcode,
  createDynamicImage,
  createDynamicQrcode,
  createDynamicText,
  createImage,
  createQrcode,
  createRect,
  createText,
} from "@/store/events/shape.create";
import { onMounted, reactive, ref } from "vue";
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
const allShapeNav = reactive([
  {
    icon: "camera-video",
    title: "多媒体",
    showIcon: false,
    type: IType.SVG,
    hotkey: "ALT + Q",
    showSubItems: false,
    event() {
      mediaPlugin.value = true;
    },
  },
  {
    icon: "upc-scan",
    title: "条形码",
    showIcon: false,
    type: IType.BARCODE,
    hotkey: "ALT + E",
    showSubItems: false,
    event() {
      createBarcode();
    },
  },
  {
    icon: "image-alt",
    title: "图片",
    showIcon: false,
    type: IType.IMAGE,
    hotkey: "ALT + E",
    showSubItems: false,
    event() {
      createImage();
    },
  },
  {
    icon: "qr-code",
    title: "二维码",
    showIcon: false,
    type: IType.QRCODE,
    hotkey: "ALT + Q",
    showSubItems: false,
    event() {
      createQrcode();
    },
  },
  {
    icon: "fonts",
    title: "文本",
    showIcon: false,
    type: IType.TEXT,
    hotkey: "ALT + T",
    showSubItems: false,
    event() {
      createText();
    },
  },
  {
    icon: "square",
    title: "矩形",
    showIcon: false,
    type: IType.RECT,
    hotkey: "ALT + R",
    showSubItems: false,
    event() {
      createRect();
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
 * todo: 选择触发
 *
 * */
const selectNav = (item: IShapeNavConfigProps) => {
  item.event && item.event();
  item.showSubItems = !item.showSubItems;
};
/**
 * todo: 创建动态字段
 *
 * */
const createDText = (item: any) => {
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
  .static-list {
    display: flex;
    li {
      flex: 20%;
      width: 20%;
    }
  }
}
</style>
