<template>
  <div class="layout-props relative">
    <!-- 分隔线 -->
    <div class="right-divider" @mousedown="mousedown"></div>
    <x-tabbar
      class="mt-2"
      :navList="navList"
      v-model:component="component"
    ></x-tabbar>
  </div>
</template>

<script setup lang="ts">
import { markRaw, ref, watch } from "vue";
import StageConfigVue from "@/modules/props/StageConfig.vue";
import PropsConfig from "@/modules/props/PropsConfig.vue";
import { INavType } from "@/interface/component/ITabbar";
import { viewMode } from "@/store/stage";
const emits = defineEmits(["update:rightFlex"]);
const component = markRaw(StageConfigVue);
const navList = ref<Array<INavType>>([
  {
    title: "常用配置",
    component: markRaw(StageConfigVue),
    active: true,
  },
  {
    title: "组件配置",
    component: markRaw(PropsConfig),
    active: false,
  },
]);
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
 * todo: watch
 *
 * */
watch(
  viewMode,
  (value) => {
    console.log(value);
  },
  {
    immediate: true,
  }
);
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
