<template>
  <div class="layout-sidebar relative h-100">
    <div class="left-divider" @mousedown="mousedown"></div>
    <x-tabbar
      :navList="navList"
      v-model:component="currentComponent"
      class="mt-2"
      v-model:index="index"
    ></x-tabbar>
  </div>
</template>

<script setup lang="ts">
import { ref, markRaw } from "vue";
import SidebarLayer from "@/modules/sidebar/SidebarLayer.vue";
import SidebarAsstes from "@/modules/sidebar/SidebarAsstes.vue";
import { INavType } from "@/interface/component/ITabbar";
var index= ref(0)
/* 当前激活的选项 */
var currentComponent = markRaw(SidebarLayer);

const navList = ref<Array<INavType>>([
  {
    title: "图层",
    component: markRaw(SidebarLayer),
    icon: "layers",
    active: true,
  },
  {
    title: "资源",
    component: markRaw(SidebarAsstes),
    icon: "cloud",
    active: false,
  },
]);

const emits = defineEmits(["update:leftFlex"]);
/**
 * todo: 点击选择时，切换组件和菜单
 *
 * */
const selectNav = (item: INavType) => {
  navList.value.forEach((item) => (item.active = false));
  item.active = true;
  currentComponent = item.component;
};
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
