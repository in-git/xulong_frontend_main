<template>
  <div class="layout-sidebar relative h-100">
    <div class="left-divider" @mousedown="mousedown"></div>
    <tabbar
      v-model:navList="comNavList"
      class="mt-2"
      v-model:index="tabbarLeftIndex"
      @onChange="setLeftComponent"
      :component="tabbarLeftComponent"
    ></tabbar>
  </div>
</template>

<script setup lang="ts">
import { getLeftNav } from "@/store/utils/system";
import { ref, markRaw, computed, onMounted } from "vue";
import tabbar from "@/modules/components/tabbar/index.vue";
import {
  tabbarLeftIndex,
  tabbarLeftComponent,
  setLeftComponent,
} from "@/modules/components/tabbar/bus";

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

const comNavList = computed(() => {
  return getLeftNav();
});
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
