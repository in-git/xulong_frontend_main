<template>
  <div class="layout-props relative">
    <!-- 分隔线 -->
    <div class="right-divider" @mousedown="mousedown"></div>
    <tabbar
      v-model:navList="comNavList"
      class="mt-8"
      v-model:index="tabbarRightIndex"
      @onChange="setRightComponent"
      :component="tabbarRightComponent"
      @onInterchange="onInterchange"
      @onAdd="onAdd"
    ></tabbar>
  </div>
</template>

<script setup lang="ts">
import { computed, markRaw, onMounted, ref, watch } from "vue";
import { addRightNav, getRightNav, interchange } from "@/store/modules/system/system.utils";
import tabbar from "@/views/paint/modules/components/tabbar/index.vue";
import {
  setRightComponent,
  tabbarRightComponent,
  tabbarRightIndex,
} from "@/views/paint/modules/components/tabbar/bus";
/**
 * todo: 根据索引设置组件
 *
 * */

const emits = defineEmits(["update:rightFlex"]);
onMounted(() => {
  setRightComponent(0);
});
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
const comNavList = computed(() => {
  return getRightNav();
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
