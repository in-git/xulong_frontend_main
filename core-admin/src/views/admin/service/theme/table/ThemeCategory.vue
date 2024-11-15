<template>
  <div v-if="themeCategoryList.length > 0">
    <a-radio-group v-model="modalValue" :options="data" @change="onChange"></a-radio-group>
  </div>
</template>

<script setup lang="ts">
import { themeCategoryList } from "@/api/selector/selector";

const emit = defineEmits(["change"]);
const modalValue = defineModel<string>();

const onChange = () => {
  emit("change");
};

const data = computed(() => {
  let result = themeCategoryList.value.map((v) => {
    return {
      label: v.label,
      value: v.label
    };
  });

  return result;
});
</script>

<style lang="scss" scoped></style>
