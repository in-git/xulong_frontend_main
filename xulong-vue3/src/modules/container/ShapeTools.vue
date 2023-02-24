<template>
  <div class="content-shortcut px-6 flex align-center">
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
        <x-icon
          name="trash"
          size="18px"
          v-tooltip.top="'清空所有图形'"
        ></x-icon>
      </li>
      <li>
        <div class="save" @click="preview">预览</div>
      </li>
    </ul>
<!-- 各种图形 -->
    <div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { IShapeNavConfigProps } from "@/interface/shape/IShape";
import { showPreview } from "@/layout/bus";
import { getUserInfo } from "@/store/utils/user";
import { allShapeNav } from "./shape-config/navList";
/**
 * todo: 选择触发
 *
 * */
const selectNav = (item: IShapeNavConfigProps) => {
  item.event && item.event();
  item.showSubItems = !item.showSubItems;
};
/**
 * todo: 执行函数
 *
 * */
/**
 * todo: 预览
 *
 * */
const preview = () => {
  if (getUserInfo()) {
    showPreview.value = true;
  }
};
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
