<template>
  <a-card class="w-[300px]" title="项目列表">
    <ul class="flex flex-col gap-4">
      <li
        v-for="(item, key) in programList"
        :key="item.key"
        @click="selectItem(item)"
        :class="{ active: form.name === item.name }"
        class="py-2 cursor-pointer hover:bg-gray-200 px-4"
      >
        {{ item.name }}
      </li>
    </ul>
  </a-card>
</template>

<script setup lang="ts">
import { getList } from '@/api/modules';
import { form } from './data';
const programList = ref();
onMounted(async () => {
  const { data } = await getList();
  programList.value = data.data;
});

const selectItem = (item: any) => {
  form.value = item;
};
</script>

<style lang="scss" scoped>
.active {
  background-color: var(--primary);
  color: white;
  border-radius: 4px;
}
</style>
