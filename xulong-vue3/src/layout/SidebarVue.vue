<template>
  <div class="layout-sidebar relative pl-4">
    <!-- 分隔线 -->
    <div class="left-divider" @mousedown="mousedown"></div>
    <div class="sidebar-header">
      <div class="flex border-bottom">
        <div
          class="px-2 cursor-pointer"
          v-for="item in navList"
          :class="{ active: item.active }"
          @click="selectNav(item)"
        >
          {{ item.title }}
        </div>
      </div>
    </div>
    <div>
      <SidebarHeader></SidebarHeader>
    </div>
    <div>
      <component :is="currentComponent"></component>
    </div>
  </div>
</template>

<script setup lang="ts">
import SidebarHeader from "@/modules/sidebar/SidebarHeader.vue";
import { ref, markRaw } from "vue";
import SidebarLayer from "@/modules/sidebar/SidebarLayer.vue";
import SidebarAsstes from "@/modules/sidebar/SidebarAsstes.vue";
/* 当前激活的选项 */
var currentComponent = markRaw(SidebarLayer);

type _NavType = {
  title: string;
  icon?: string;
  component: any;
  active: boolean;
};
const navList = ref<Array<_NavType>>([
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
const selectNav = (item: _NavType) => {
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

  .sidebar-header {
    white-space: nowrap;
    line-height: $line-height;

    .border-bottom {
      border-bottom: 1px solid #eee;
    }
  }
  .active {
    border: none;
    border-bottom: 1px solid $primary;
    font-weight: 600;
  }
}
</style>
