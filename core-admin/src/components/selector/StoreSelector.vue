<template>
  <div>
    <ul class="w-[300px] grid grid-cols-2 gap-2">
      <li
        v-for="item in storeList"
        class="px-4 py-2 text-center cursor-pointer"
        :class="{ active: selectedKeys?.includes(item.value as any) }"
        :key="item.value"
        @click="onSelect(item)"
      >
        {{ item.label }}
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { fetchStoreData, storeList } from "@/api/selector/selector";

const selectedKeys = defineModel<string[]>();

const props = defineProps<{
  multiple: boolean;
}>();

const onSelect = (data: any) => {
  if (props.multiple) {
    if (selectedKeys.value?.includes(data.value)) {
      selectedKeys.value = selectedKeys.value.filter((item) => item !== data.value);
    } else {
      selectedKeys.value?.push(data.value);
    }
  } else {
    selectedKeys.value = [data.value];
  }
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
