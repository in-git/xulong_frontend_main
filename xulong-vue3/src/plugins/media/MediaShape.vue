<template>
  <x-drag
    class="media-panel"
    title="多媒体"
    v-if="mediaPlugin"
    @onClose="mediaPlugin = false"
  >
    <div class="media-list">
      <x-tab v-model:index="tab" :data="tabbar">
        <div data-tab="1">

          <ul class="flex gc-4 mt-4">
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
        <div data-tab="2">123</div>
      </x-tab>
    </div>
  </x-drag>
</template>

<script setup lang="ts">
import { onMounted, ref } from "vue";
import { getFileName } from "@/utils/reg";
import { createSVG } from "@/store/events/shape.create";
import { mediaPlugin } from ".";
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

const tab = ref(0);
const tabbar = ref([
  {
    title: "SVG",
  },
  {
    title: "视频",
  },
]);
function selectItem(item: any) {
  createSVG(item.src);
}
</script>

<style lang="scss" scoped>
.media-panel {
  position: absolute;
  width: 300px;
  height: 400px;
  left: 30%;
  top: calc(50% - 200px);
  border-radius: $radius-small;
  z-index: 50;
  img {
    width: 30px;
    height: 30px;
    object-fit: fill;
  }
  .media-list {
    background-color: #f8f8f8;
    padding: 0 8px;
    height: 100%;
  }
  .header {
    border-bottom: 1px solid #999;
    padding-bottom: 4px;
  }
}
</style>
