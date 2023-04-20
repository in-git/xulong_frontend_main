<template>
  <div class="layout-sidebar relative h-100">
    <div class="left-divider" @mousedown="mousedown"></div>
    <a-tabs default-active-key="1">
      <a-tab-pane key="1" title="动态属性">
        <DynamicShapeContainer />
      </a-tab-pane>
      <a-tab-pane key="2" title="图层"> <SidebarLayer /> </a-tab-pane>
      <a-tab-pane key="3" title="模板列表">
        <SidebarAsstes />
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from "vue";
import { setLeftComponent } from "@/views/paint/modules/components/tabbar/bus";
import SidebarLayer from "@/views/paint/modules/sidebar/SidebarLayer.vue";
import SidebarAsstes from "@/views/paint/modules/sidebar/SidebarAsstes.vue";
import DynamicShapeContainer from "@/views/paint/modules/sidebar/DynamicShapeContainer.vue";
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
