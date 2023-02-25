

<template>
  <div class="svg-panel" v-draggable="true">
    <x-drag title="SVG 图形" @onClose="onClose">
      <div class="svg-list mt-2">
        <ul class="flex gc-4">
          <li
            v-for="item in svgList"
            :key="item.title"
            class="flex flex-s flex-col cursor-pointer"
            @click="selectItem(item)"
          >
            <img :src="item.src" width="40" />
            <div class="text-12 text-888 mt-2">{{ item.title }}</div>
          </li>
        </ul>
      </div>
    </x-drag>
  </div>
</template>

<script setup lang="ts">
import { closeComponent } from "./bus";
import circleSvg from "@/assets/svg/circle.svg";
import { onMounted, ref } from "vue";
import { getFileName } from "@/utils/reg";
import { createSVG } from "@/store/events/shape.create";
let svgList = ref([] as any);
onMounted(() => {
  var svgs = import.meta.glob(`/src/assets/svg/*.svg`);
  for (const path in svgs) {
    var fileName = getFileName(path);
    svgList.value.push({
      title: fileName,
      src: path,
    });
  }
});
function selectItem(item:any) {
  createSVG(item.src);
}
function onClose() {
  closeComponent();
}
</script>

<style lang="scss" scoped>
.svg-panel {
  position: absolute;
  width: 400px;
  height: 240px;
  top: -252px;
  left: 50%;
  transform: translateX(-50%);
  border-radius: $radius-small;
  z-index: 50;
  img {
    width: 40px;
    height: 40px;
    object-fit: fill;
  }
  li {
  }
}
</style>