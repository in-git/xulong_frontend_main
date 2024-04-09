<template>
  <div v-show="visible" v-if="visible" class="file-selector flex flex-col">
    <HeadVue @change="onChange" @update:visible="emit('update:visible', false)"></HeadVue>
    <CardVue :limit="limit"></CardVue>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import CardVue from "./card/Card.vue";
import { selectedLibrary } from "./card/data";
import { libraryQuery } from "./data/table";
import HeadVue from "./head/Head.vue";

const emit = defineEmits(["update:visible", "change"]);
const props = withDefaults(
  defineProps<{
    visible: boolean | undefined;
    limit?: number;
    type?: "0" | "1";
  }>(),
  {
    limit: 1,
    type: "0"
  }
);
const onChange = () => {
  emit("change", selectedLibrary.value);
  emit("update:visible", false);
};
onMounted(() => {
  libraryQuery.value.type = props.type;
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
  min-height: 700px;
  background: white;
  z-index: 100;
  border-radius: 4px;
  box-shadow: 0 0 15px #80808081;
}
</style>
