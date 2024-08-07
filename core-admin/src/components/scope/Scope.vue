<template>
  <a-select v-model="model" allow-clear :options="scopeOptions" @change="onChange"> </a-select>
</template>

<script setup lang="ts">
import { scopeOptions } from "@/data/system/selection";
import { ref, watch } from "vue";

const model = ref();

const emit = defineEmits(["update:modelValue", "change"]);
const props = defineProps<{
  modelValue: string | number | undefined;
}>();
const onChange = () => {
  emit("update:modelValue", model.value);
  emit("change", model.value);
};
watch(
  props,
  () => {
    model.value = props.modelValue;
  },
  {
    deep: true,
    immediate: true
  }
);
</script>

<style lang="scss" scoped></style>
