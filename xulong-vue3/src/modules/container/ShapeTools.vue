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
        <x-icon name="trash" size="18px" v-tooltip.top="'清空所有图形'"></x-icon>
      </li>
      <li>
        <div class="save" @click="preview">预览</div>
      </li>
    </ul>
    <!-- 各种图形 -->
    <component :is="showShapeComponents" v-show="!!showShapeComponents"></component>
  </div>
</template>

<script setup lang="ts">
import { showLogin, showPreview } from "@/layout/bus";
import { getUserInfo } from "@/store/utils/user";
import { markRaw, ref } from "vue";
import { createCanvas, createSVG ,createText} from '@/store/events/shape.create';
import { IShapeNavConfigProps, ShapeTypeEnum } from '@/interface/shape/IShape';
import { createRect } from '@/store/events/shape.create';
import { reactive } from 'vue';
import SvgPanelVue from './panel/SvgPanel.vue';
import { showCanvasPanel, showShapeComponents } from './panel/bus';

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
  }else{
    showLogin.value=true
  }
};

const allShapeNav = reactive([
  {
    icon: "square",
    title: "矩形",
    showIcon: false,
    type: ShapeTypeEnum.rect,
    hotkey: "CTRL + R",
    showSubItems: false,
    event() {
      createRect();
    },
  },
  {
    icon: "fonts",
    title: "文本",
    showIcon: false,
    type: ShapeTypeEnum.fonts,
    hotkey: "CTRL + T",
    showSubItems: false,
    event() {
      createText();
    },
  },
  {
    icon: "filetype-svg",
    title: "SVG",
    showIcon: false,
    type: ShapeTypeEnum.rect,
    hotkey: "CTRL + Q",
    showSubItems: false,
    event() {
      showShapeComponents.value= markRaw(SvgPanelVue)
    },
  },
  {
    icon: "pencil",
    title: "手绘",
    showIcon: false,
    type: ShapeTypeEnum.rect,
    hotkey: "CTRL + Q",
    showSubItems: false,
    event() {
      showCanvasPanel.value=true
    },
  },
]);
</script>

<style lang="scss" scoped>
.content-shortcut {
  position: absolute;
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
  .sub-list {
    position: absolute;
    bottom: calc(100%);
    background-color: #1f1f1f;
    line-height: 42px;
    text-align: left;
    color: white;
    overflow: hidden;
    border-radius: $radius-small;
    width: 200px;
    z-index: 10;
    div {
      &:hover {
        background-color: #3d3d3d;
      }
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
