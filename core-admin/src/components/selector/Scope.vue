<template>
  <div class="w-full">
    <a-radio-group
      v-if="type === 'radio'"
      v-model="model"
      allow-clear
      :options="comOptions"
      @change="onChange"
      :type="'button'"
    />
    <a-select
      class="w-full"
      v-else
      v-model="model"
      allow-clear
      :options="comOptions"
      @change="onChange"
    />
  </div>
</template>

<script setup lang="ts">
import { scopeOptions } from "@/data/system/selection";
const tc = translate("公共模块");
const model = ref();
const emit = defineEmits(["update:modelValue", "change"]);
const props = withDefaults(
  defineProps<{
    modelValue: string | number | undefined;
    type?: "select" | "radio";
    include?: any;
    exclude?: any;
  }>(),
  {
    exclude: [],
    include: ["1", "2", "3", "4", "5", "-"]
  }
);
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
  if (props.exclude.length > 0) {
    return scopeOptions.filter((v) => {
      return props.exclude?.includes(v.value);
    });
  }

  return scopeOptions.filter((v) => {
    return props.include?.includes(v.value);
  });
});
</script>

<style lang="scss" scoped></style>
