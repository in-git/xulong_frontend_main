<template>
  <div>
    <ul class="w-[300px] grid grid-cols-2 gap-2" v-if="mode === 'list'">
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
    <a-select v-else :options="storeList" allowClear v-model="selectedKeys"> </a-select>
  </div>
</template>

<script setup lang="ts">
import { fetchStoreData, storeList } from "@/api/selector/selector";

const selectedKeys = defineModel<string[]>();
const emit = defineEmits(["onchange"]);

const props = withDefaults(
  defineProps<{
    multiple?: boolean;
    mode?: "select" | "list";
  }>(),
  {
    multiple: false,
    mode: "select"
  }
);

const onSelect = (data: any) => {
  if (props.multiple) {
    if (selectedKeys.value?.includes(data.value)) {
      selectedKeys.value = selectedKeys.value.filter((item) => item !== data.value);
    } else {
      selectedKeys.value?.push(data.value);
    }
    emit("onchange", selectedKeys.value);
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
