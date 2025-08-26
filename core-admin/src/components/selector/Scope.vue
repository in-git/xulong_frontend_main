<template>
  <div class="w-full">
    <a-radio-group
      v-if="type === 'radio'"
      v-model="model"
      allow-clear
      :options="translateOptions(comOptions, '公共模块')"
      @change="onChange"
      :type="'button'"
    />
    <a-select
      class="w-full"
      v-else
      v-model="model"
      allow-clear
      :options="translateOptions(comOptions, '公共模块')"
      @change="onChange"
    />
  </div>
</template>

<script setup lang="ts">
import { scopeOptions } from "@/data/options/selection";
const model = defineModel();
const tc = translate("公共模块");
const emit = defineEmits(["change"]);
const props = withDefaults(
  defineProps<{
    type?: "select" | "radio";
    include?: any;
    exclude?: any;
  }>(),
  {
    exclude: [],
    include: ["1", "2", "3", "4", "5", "-"]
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

const onChange = () => {
  emit("change");
};
</script>

<style lang="scss" scoped></style>
