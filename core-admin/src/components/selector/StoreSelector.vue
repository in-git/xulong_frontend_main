<template>
  <div class="">
    <div class="w-[300px] h-[400px]" v-if="mode === 'list'">
      <ul class="overflow-auto grid grid-cols-2 gap-2 place-content-start">
        <li
          v-for="item in storeList"
          class="px-4 py-2 text-center cursor-pointer h-fit"
          :class="{ active: selected === item.value }"
          :key="item.value"
          @click="onSelect(item.value)"
        >
          {{ item.label }}
        </li>
      </ul>
      <a-empty v-if="storeList.length === 0" class=""></a-empty>
    </div>

    <a-select
      @change="onSelect"
      v-else-if="mode === 'select'"
      :options="storeList"
      allowClear
      v-model="selected"
    >
    </a-select>
  </div>
</template>

<script setup lang="ts">
import { fetchStoreData, storeList } from "@/api/selector/selector";

const selected = defineModel<string>();
const emit = defineEmits(["change"]);

const props = withDefaults(
  defineProps<{
    mode?: "select" | "list";
  }>(),
  {
    multiple: false,
    mode: "select"
  }
);

const onSelect = (data: any) => {
  selected.value = data;
  emit("change", data);
};
onMounted(() => {
  fetchStoreData();
});
</script>

<style lang="scss" scoped>
.active {
  background: var(--primary);
  color: white;
}
</style>
