<template>
  <div class="layout-props relative">
    <!-- 分隔线 -->
    <div class="right-divider" @mousedown="mousedown"></div>
    <a-tabs default-active-key="1">
      <a-tab-pane key="1" title="画板配置"> <StageConfig /> </a-tab-pane>
      <a-tab-pane key="2" title="属性配置"> <PropsConfig /> </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import StageConfig from "@/views/paint/modules/props/StageConfig.vue";
import PropsConfig from "@/views/paint/modules/props/PropsConfig.vue";

const emits = defineEmits(["update:rightFlex"]);
const props = defineProps({
  rightFlex: {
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
    if (!props.rightFlex) return;
    if (evt.x >= window.innerWidth - 200 || evt.x < window.innerWidth - 500) {
      return;
    }
    emits("update:rightFlex", window.innerWidth - evt.x);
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
.layout-props {
  background-color: white;
  min-width: 260px;
  .right-divider {
    height: 100%;
    background-color: #eee;
    width: 4px;
    cursor: ew-resize;
    position: absolute;
    top: 0;
    right: 100%;
  }
}
</style>
