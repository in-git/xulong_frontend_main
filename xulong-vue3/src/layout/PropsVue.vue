<template>
  <div class="layout-props relative">
    <!-- 分隔线 -->
    <div class="right-divider" @mousedown="mousedown"></div>
    <x-tabbar
      class="mt-2"
      :navList="comNavList"
      v-model:index="index"
      :key="index"
      @onAdd="onAdd"
    ></x-tabbar>
  </div>
</template>

<script setup lang="ts">
import { computed, markRaw, ref, watch } from "vue";
import { INavType } from "@/interface/component/ITabbar";
import { viewMode } from "@/store/static/stage";
import { addRightNav, getRightNav } from "@/store/utils/system";
const emits = defineEmits(["update:rightFlex"]);
const index = ref(0);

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
/**
 * todo: 拖拽放下的时候，进行
 *  1.从右边删除一个节点
 *  2.将新的节点添加到现在这个位置
 *
 * */
function onAdd(item: any) {
  addRightNav(item);
}
/**
 * todo: watch
 *
 * */
watch(
  viewMode,
  (value) => {
    index.value = value ? 0 : 1;
  },
  {
    immediate: true,
  }
);
const comNavList = computed(() => {
  return getRightNav();
});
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
