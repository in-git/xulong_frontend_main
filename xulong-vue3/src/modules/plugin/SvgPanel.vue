<template>
  <div class="svg-panel" v-draggable="true">
    <x-drag title="SVG 图形" @onClose="onClose">
      <div class="svg-list pt-2">
        <div class="mb-2 header flex align-center">
          <x-icon name="list" size="16px"></x-icon>
          <span class="text-12 text-999">基础图形列表</span>
        </div>
        <ul class="flex gc-4">
          <li
            v-for="item in svgList"
            :key="item.title"
            class="flex flex-s flex-col cursor-pointer"
            @click="selectItem(item)"
          >
            <img :src="item.src" />
            <div class="text-12 text-555 mt-2">{{ item.title }}</div>
          </li>
        </ul>
      </div>
    </x-drag>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { getFileName } from "@/utils/reg";
import { createSVG } from "@/store/events/shape.create";
import { deletePanelComponent, PanelEnum } from "./bus";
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
  deletePanelComponent(PanelEnum.SVG);
}
</script>

<style lang="scss" scoped>
.svg-panel {
  position: absolute;
  width: 200px;
  height: 340px;
  height: 400px;
  left: 65%;
  top: calc(50% - 200px);
  border-radius: $radius-small;
  z-index: 50;
  img {
    width: 30px;
    height: 30px;
    object-fit: fill;
  }
  .svg-list {
    height: calc(100%);
    background-color: #f8f8f8;
    padding: 0 8px;
  }
  .header {
    border-bottom: 1px solid #999;
    padding-bottom: 4px;
  }
}
</style>
