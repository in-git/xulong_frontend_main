<template>
  <a-select
    class="w-[200px]"
    allowClear
    v-model="selected"
    :options="options"
    allow-search
  ></a-select>
</template>

<script setup lang="ts">
import { fetchStoreData, storeList } from "@/api/selector/selector";

const selected = defineModel<string>();
const keyword = ref();
onMounted(async () => {
  fetchStoreData();
});

const options = computed(() => {
  return storeList.value.filter((v) => {
    return !v.label.includes(keyword.value);
  });
});
</script>

<style lang="scss" scoped></style>
