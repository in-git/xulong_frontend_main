

<template>
  <div class="svg-panel" v-draggable="true">
    <x-drag title="SVG 图形" @onClose="onClose">
      <div class="svg-list mt-2">
        <div class="mb-2 header">
          <x-icon name="list"></x-icon>
          <span class="text-12 text-999">基础图形列表</span>
        </div>
        <ul class="flex gc-4">
          <li
            v-for="item in svgList"
            :key="item.title"
            class="flex flex-s flex-col cursor-pointer"
            @click="selectItem(item)"
          >
            <img :src="item.src"  />
            <div class="text-12 text-888 mt-2">{{ item.title }}</div>
          </li>
        </ul>
      </div>
    </x-drag>
  </div>
</template>

<script setup lang="ts">
import { closeComponent } from "./bus";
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
function selectItem(item: any) {
  createSVG(item.src);
}
function onClose() {
  closeComponent();
}
</script>

<style lang="scss" scoped>
.svg-panel {
  position: absolute;
  width: 500px;
  height: 340px;
  top: -360px;
  left: 50%;
  transform: translateX(-50%);
  border-radius: $radius-small;
  z-index: 50;
  img {
    width: 30px;
    height: 30px;
    object-fit: fill;
  }
  .svg-list {
    height: calc(100% - 52px);
    background-color: #f8f8f8;
    padding: 8px 12px;
  }
  .header{
    border-bottom: 1px solid #999;
    padding-bottom: 4px;
  }
}
</style>