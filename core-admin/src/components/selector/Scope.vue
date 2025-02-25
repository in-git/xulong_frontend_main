<template>
  <div>
    <a-radio-group v-if="type === 'radio'" v-model="model" allow-clear :options="comOptions" @change="onChange"
      :type="'button'" />
    <a-select v-else v-model="model" allow-clear :options="scopeOptions" @change="onChange" />
  </div>
</template>

<script setup lang="ts">
import { scopeOptions } from "@/data/system/selection";

const model = ref();
const emit = defineEmits(["update:modelValue", "change"]);
const props = withDefaults(defineProps<{
  modelValue: string | number | undefined;
  type?: "select" | "radio";
  exclude?: any
}>(), {
  exclude: ["1", "2", "3", "4", "5", "-"]
});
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

const comOptions = computed(() => {
  return scopeOptions.filter((v => {
    return !props.exclude?.includes(v.value)
  }))
})
</script>

<style lang="scss" scoped></style>
