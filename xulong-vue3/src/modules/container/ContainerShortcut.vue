<template>
  <div class="content-shortcut px-4">
    <ul class="flex gc-4 justify-between align-center nav-ul">
      <li
        v-for="item in allShapeNav"
        class="px-1"
        :title="item.title"
        @click.self="selectNav(item)"
        @mouseenter="item.showSubItems = true"
        @mouseleave="item.showSubItems = false"
      >
        <!-- 子属性 -->
        <div class="sub-list" v-show="item.showSubItems">
          <div
            v-for="v in item.children"
            class="px-2 flex justify-between"
            @click="execEvent(v, item)"
          >
            <div>
              <x-icon :name="item.icon" class="mr-2"></x-icon>
              <span>{{ item.title }}</span>
            </div>
            <div class="text-999 text-12">
              {{ item.hotkey }}
            </div>
          </div>
        </div>
        <!-- 底部导航 -->
        <x-icon :name="item.icon" size="18px"></x-icon>
        <x-icon
          name="chevron-compact-up"
          size="8px"
          color="#999"
          v-if="item.children"
          class="ml-1"
        ></x-icon>
      </li>
      <x-div minH="20px" w="2px" h="100%" bg="#eee"></x-div>
      <li>
        <div>
          <x-icon name="trash" size="18px" title="清空所有图形"></x-icon>
        </div>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { IShapeNavConfigProps } from "@/interface/shape/IShape";
import { allShapeNav } from "@/store/shape.config";
/**
 * todo: 选择触发
 *
 * */
const selectNav = (item: IShapeNavConfigProps) => {
  item.showSubItems = !item.showSubItems;
};

/**
 * todo: 执行函数
 *
 * */
const execEvent = (
  item: IShapeNavConfigProps,
  parent: IShapeNavConfigProps
) => {
  item.event && item.event();
  parent.showSubItems = false;
};

/**
 * todo: 关闭子菜单
 *
 * */
const closeSubItems = (item: IShapeNavConfigProps) => {
  item.showSubItems = false;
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
  line-height: 48px;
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
}
</style>
