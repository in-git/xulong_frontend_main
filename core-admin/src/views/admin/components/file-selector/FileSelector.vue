<template>
  <div v-if="visible" class="file-selector">
    <div class="inner w-[80%] h-[80%] flex flex-col">
      <HeadVue @close="visible = false" :disable-selected="!!type" @change="onChange"></HeadVue>
      <CardVue :limit="limit" :type="type"></CardVue>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Library } from "@/api/service/library/types";
import CardVue from "./card/Card.vue";
import { selectedLibrary } from "./card/data";
import { resetQuery } from "./data/table";
import HeadVue from "./head/Head.vue";

const emit = defineEmits<{
  (e: "change", data: Library[]): void;
  // 可以定义其他事件...
}>();
const visible = defineModel<boolean>("visible");
withDefaults(
  defineProps<{
    limit?: number;
    // "0" | "1"，图片或视频
    type?: string;
    sizeId?: string;
  }>(),
  {
    limit: 1
  }
);
const onChange = () => {
  visible.value = false;
  emit("change", selectedLibrary.value);
};

onUnmounted(() => {
  resetQuery();
});
</script>

<style lang="scss" scoped>
.file-selector {
  width: 100%;
  height: 100vh;
  background: rgba(31, 31, 31, 0.685);
  z-index: 1000;
  border-radius: 4px;
  top: 0;
  left: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  position: fixed;
  .inner {
    background: white;
    overflow: auto;
    border-radius: 8px;
  }
}
</style>
