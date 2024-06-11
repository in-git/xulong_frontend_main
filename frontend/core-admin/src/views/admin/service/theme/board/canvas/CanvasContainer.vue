<template>
  <div class="container">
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
        :resizable="false"
        :draggable="edit"
        @click="selectItem(item)"
      >
        <img :src="item.imageSrc" class="w-100 h-100" />
      </draggable-resizable-vue>
    </div>
  </div>
</template>

<script setup lang="ts">
import DraggableResizableVue from "draggable-resizable-vue3";
import { computed, CSSProperties, ref } from "vue";
import { DragBox } from "../data/types";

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

const style = computed((): CSSProperties => {
  return {
    width: `${props.width}px`,
    height: `${props.height}px`,
    background: `url(${props.background})`
  };
});
</script>

<style lang="scss" scoped>
$hh: 42px;
.parent {
  border: 1px dashed #ddd;
  height: calc(100% - $hh);
  width: 100%;
}

.container {
  width: 100%;
  height: calc(100% - $hh);
  border: 1px solid #ddd;
  display: flex;
  justify-content: center;
  align-items: center;
  background-size: cover;
  background-position: center;

  .active {
    border: 1px solid var(--primary) !important;
  }
}
</style>
