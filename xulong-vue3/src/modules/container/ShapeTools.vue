<template>
  <div class="content-shortcut relative px-6 flex align-center">
    <ul class="flex gc-4 justify-between align-center nav-ul">
      <li
        v-for="item in allShapeNav"
        class="px-1"
        v-tooltip.top="item.title"
        @click="selectNav(item)"
        @mouseenter="item.showSubItems = true"
        :key="item.title"
      >
        <!-- 底部导航 -->
        <x-icon :name="item.icon" size="18px"></x-icon>
      </li>
      <!-- 分割线 -->
      <x-div minH="20px" w="2px" h="100%" bg="#eee"></x-div>
      <li>
        <div class="save" @click="preview">预览</div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { showLogin, showPreview } from "@/layout/bus";
import { getUserInfo } from "@/store/utils/user";

import {
  createBarcode,
  createImage,
  createQrcode,
  createText,
} from "@/store/events/shape.create";
import { IShapeNavConfigProps } from "@/interface/shape/IShape";
import { createRect } from "@/store/events/shape.create";
import { reactive } from "vue";
import { IType } from "@/interface/shape/IStage";
import { svgPluginConfig } from "@/plugins/svg";
import { dynamicTextConfig } from "@/plugins/dynamic-text";

/**
 * todo: 选择触发
 *
 * */
const selectNav = (item: IShapeNavConfigProps) => {
  item.event && item.event();
  item.showSubItems = !item.showSubItems;
};
/**
 * todo: 预览
 *
 * */
const preview = () => {
  if (getUserInfo()) {
    showPreview.value = true;
  } else {
    showLogin.value = true;
  }
};

const allShapeNav = reactive([
  {
    icon: "filetype-svg",
    title: "SVG",
    showIcon: false,
    type: IType.SVG,
    hotkey: "ALT + Q",
    showSubItems: false,
    event() {
      svgPluginConfig.value = true;
    },
  },
  // {
  //   icon: "pencil",
  //   title: "手绘",
  //   showIcon: false,
  //   type: ShapeTypeEnum.rect,
  //   hotkey: "ALT + Q",
  //   showSubItems: false,
  //   event() {
  //     addPanelComponent(PanelEnum.CANVAS);
  //   },
  // },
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
    icon: "file-earmark-font-fill",
    title: "动态字段",
    showIcon: false,
    type: IType.DTEXT,
    hotkey: "ALT + Q",
    showSubItems: false,
    event() {
      dynamicTextConfig.value = true;
    },
  },
]);
</script>

<style lang="scss" scoped>
.content-shortcut {
  position: fixed;
  bottom: 60px;
  left: 50%;
  transform: translateX(-50%);
  background-color: white;
  border: 1px solid #eee;
  height: 48px;
  border-radius: 24px;
  z-index: 60;
  .nav-ul {
    li {
      cursor: pointer;
      text-align: center;
    }
  }

  .save {
    background-color: $primary;
    color: white;
    width: 60px;
    line-height: 24px;
    border-radius: 2px;
  }
}
</style>
