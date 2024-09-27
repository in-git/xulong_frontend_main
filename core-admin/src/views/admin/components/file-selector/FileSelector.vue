<template>
  <div v-show="visible" v-if="visible" class="file-selector flex flex-col">
    <HeadVue
      :disable-selected="!!type"
      @change="onChange"
      @update:visible="emit('update:visible', false)"
    ></HeadVue>
    <CardVue :limit="limit" :type="type"></CardVue>
  </div>
</template>

<script setup lang="ts">
import { onUnmounted } from "vue";
import CardVue from "./card/Card.vue";
import { selectedLibrary } from "./card/data";
import { resetQuery } from "./data/table";
import HeadVue from "./head/Head.vue";

const emit = defineEmits(["update:visible", "change"]);

withDefaults(
  defineProps<{
    visible: boolean | undefined;
    limit?: number;
    // "0" | "1"
    type?: any;
  }>(),
  {
    limit: 1
  }
);
const onChange = () => {
  emit("change", selectedLibrary.value);
  emit("update:visible", false);
};

onUnmounted(() => {
  emit("update:visible", false);
  resetQuery();
});
</script>

<style lang="scss" scoped>
.file-selector {
  position: fixed;
  top: calc(5%);
  left: calc(10%);
  width: 80%;
  min-width: 900px;
  height: 90%;
  background: white;
  z-index: 100;
  border-radius: 4px;
  box-shadow: 0 0 15px #80808081;
  overflow-y: auto;
}
</style>
