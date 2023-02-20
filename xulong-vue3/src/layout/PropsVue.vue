<template>
  <div class="layout-props relative">
    <!-- 分隔线 -->
    <div class="right-divider" @mousedown="mousedown"></div>

    <div class="text-primary">实际内容</div>
    <div>
      Lorem ipsum, dolor sit amet consectetur adipisicing elit. Fuga vero
      aperiam laudantium? Recusandae fugit nobis nihil, impedit, asperiores iste
      eos veniam aliquid dolores voluptatem tenetur perspiciatis, eum optio
      expedita laborum.
    </div>
  </div>
</template>

<script setup lang="ts">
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
    console.log(evt.x, window.innerWidth);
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
