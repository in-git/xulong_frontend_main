<template>
  <div class="layout-sidebar relative pl-4">
    <!-- 分隔线 -->
    <div class="left-divider" @mousedown="mousedown"></div>

    <div>实际内容</div>
    <div>
      Lorem ipsum, dolor sit amet consectetur adipisicing elit. Fuga vero
      aperiam laudantium? Recusandae fugit nobis nihil, impedit, asperiores iste
      eos veniam aliquid dolores voluptatem tenetur perspiciatis, eum optio
      expedita laborum.
    </div>
  </div>
</template>

<script setup lang="ts">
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
