<template>
  <div class="canvas-container">
    <div class="parent" :style="style">
      <draggable-resizable-vue
        v-for="item in data"
        :key="item.id"
        v-model:x="item.x"
        v-model:y="item.y"
        v-model:h="item.h"
        v-model:w="item.w"
        :class="[{ active: item.id === current?.id }]"
        parent=".parent"
        :z="item.z"
        :resizable="false"
        :scale="scale"
        :draggable="edit"
        @click="selectItem(item)"
      >
        <img :src="item.imageSrc" class="w-100 h-100" />
      </draggable-resizable-vue>
      <!-- 宽高 -->
      <div class="line-w">
        <div>{{ width }}px</div>
      </div>
      <div class="line-h">
        <div>{{ height }}px</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useEventListener } from "@vueuse/core";
import DraggableResizableVue from "draggable-resizable-vue3";
import { computed, CSSProperties, ref } from "vue";
import { DragBox } from "../data/types";

const scale = ref(1);
const props = defineProps<{
  data: DragBox[];
  modelValue?: DragBox;
  width: number;
  height: number;
  background: string;
  edit?: boolean;
}>();
const current = ref<DragBox>();
const emit = defineEmits(["update:modelValue"]);

const selectItem = (item: DragBox) => {
  current.value = item;
  emit("update:modelValue", item);
};

useEventListener("wheel", (e) => {
  const delta = e.deltaY > 0 ? 0.1 : -0.1;
  scale.value = Math.min(Math.max(scale.value + delta, 0.5), 2);
});
const style = computed((): CSSProperties => {
  return {
    width: `${props.width}px`,
    height: `${props.height}px`,
    background: `url(${props.background})`,
    transform: `scale(${scale.value})`
  };
});
</script>

<style lang="scss" scoped>
.parent {
  border: 1px dashed #ddd;
  height: 100%;
  width: 100%;
  position: relative;
}

.canvas-container {
  width: 100%;
  height: 100% !important;
  border: 1px solid #ddd;
  display: flex;
  justify-content: center;
  align-items: center;
  background-size: cover;
  background-position: center;
  overflow: hidden;
  .active {
    border: 1px solid var(--primary) !important;
  }
}
.line-h {
  position: absolute;
  height: 100%;
  right: -24px;
  top: 0;
  z-index: 10;
  writing-mode: vertical-rl;
  text-orientation: upright;
  text-align: center;
}
.line-w {
  position: absolute;
  width: 100%;
  left: 0;
  top: calc(100%);
  z-index: 10;
  text-align: center;
}
</style>
