<template>
  <div class="layout-sidebar relative h-100">
    <div class="left-divider" @mousedown="mousedown"></div>
    <tabbar
      v-model:navList="comNavList"
      class="mt-8"
      @onChange="setLeftComponent"
      :component="tabbarLeftComponent"
      @onAdd="onAdd"
      @onInterchange="onInterchange"
    ></tabbar>
  </div>
</template>

<script setup lang="ts">
import { addLeftNav, getLeftNav, interchange } from "@/store/modules/system/system.utils";
import { ref, markRaw, computed, onMounted } from "vue";
import tabbar from "@/views/paint/modules/components/tabbar/index.vue";
import {
  tabbarLeftComponent,
  setLeftComponent,
} from "@/views/paint/modules/components/tabbar/bus";
import { INavType } from "@/interface/component/ITabbar";

onMounted(() => {
  setLeftComponent(0);
});

/* 当前激活的选项 */

const emits = defineEmits(["update:leftFlex"]);
const props = defineProps({
  leftFlex: {
    type: Number,
  },
});
/**
 * todo: 鼠标按下
 *
 * */
const mousedown = (e: MouseEvent) => {
  /**
   * todo:鼠标移动
   *
   * */

  const mousemove = (evt: MouseEvent) => {
    if (!props.leftFlex) return;
    if (evt.x < 200 || evt.x > 500) return;
    emits("update:leftFlex", evt.x);
  };
  const mouseup = () => {
    window.removeEventListener("mouseup", mouseup);
    window.removeEventListener("mousemove", mousemove);
  };
  window.addEventListener("mousemove", mousemove);
  window.addEventListener("mouseup", mouseup);
};
/**
 * todo:
 *
 * */
const onAdd = (item: INavType) => {
  addLeftNav(item);
};
const comNavList = computed(() => {
  return getLeftNav();
});

/**
 * todo: 拖拽交换位置
 *
 * */
const onInterchange = (id1: string, id2: string) => {
  interchange(comNavList.value, id1, id2);
};
</script>

<style lang="scss" scoped>
.layout-sidebar {
  background-color: white;
  .left-divider {
    height: 100%;
    background-color: #eee;
    width: 4px;
    cursor: ew-resize;
    position: absolute;
    top: 0;
    left: 100%;
    z-index: 10;
  }
}
</style>
