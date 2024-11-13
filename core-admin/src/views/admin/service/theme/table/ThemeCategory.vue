<template>
  <div v-if="themeCategoryList.length > 0">
    <a-radio-group v-model="modalValue" :options="data" @change="onChange"></a-radio-group>
  </div>
</template>

<script setup lang="ts">
import { themeCategoryList } from "@/api/selector/selector";

const emit = defineEmits(["change"]);
const modalValue = defineModel<string>();
console.log(themeCategoryList.value);
const onChange = () => {
  emit("change", modalValue.value);
};
const data = computed(() => {
  return themeCategoryList.value.map((v) => {
    return {
      label: v.label,
      value: v.id
    };
  });
});
</script>

<style lang="scss" scoped></style>
