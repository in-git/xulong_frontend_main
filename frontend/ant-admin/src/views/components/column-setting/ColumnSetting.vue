<template>
  <div class="column-setting">
    <div class="config p-12">
      <a-flex justify="space-between" class="mb-24" :align="'center'">
        <h4 class="text-bold text-18 flex flex-s h-100">
          Selected
          <a-tag class="ml-12">{{ hasSelected.length }}</a-tag>
        </h4>
        <a-button type="link" danger @click="reset">
          <template #icon>
            <UndoOutlined />
          </template>
          Reset
        </a-button>
      </a-flex>

      <div class="flex flex-wrap g-4">
        <div class="tag" v-for="(item, key) in hasSelected" :key="key">
          <span class="mr-4">{{ item.title }}</span>
          <CloseOutlined @click="deleteFiled(item)" class="text-999" />
        </div>
      </div>
      <a-divider></a-divider>

      <h4 class="text-bold text-18 mt-24 mb-12">
        Unselected
        <a-tag class="ml-12">{{ unselected.length }}</a-tag>
      </h4>
      <a-card>
        <a-flex :gap="8" wrap="wrap" v-if="unselected.length > 0">
          <template v-for="item in unselected">
            <a-tag class="cursor-pointer" @click="addFiled(item)">
              {{ item.title }}
              <template #icon>
                <PlusOutlined />
              </template>
            </a-tag>
          </template>
        </a-flex>
        <a-empty v-else></a-empty>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import useColumnsStore, { type TableColumn } from '@/store/columns/columns';
import { findColumnByName } from '@/store/columns/utils';
import type { SystemModule } from '@/store/page/types';
import type { UndoOutlined } from '@ant-design/icons-vue';
import { useCloned } from '@vueuse/core';

type CustomColumns = TableColumn & { default: boolean };
const columnStore = useColumnsStore();

const props = defineProps<{
  data: {
    key: SystemModule;
    columns: CustomColumns[];
  };
}>();
onMounted(() => {
  const isExist = findColumnByName(props.data.key);
  if (!isExist) {
    const { key, columns } = props.data;
    const selectedData = columns.filter(e => {
      e.ellipsis = true;
      if (e.default) return e;
    });
    const unselectedData = columns.filter(e => {
      e.ellipsis = true;
      if (!e.default) return e;
    });
    columnStore.$state.data.push({
      key,
      unselected: unselectedData,
      selected: selectedData,
      raw: props.data.columns,
    });
  }
});
const addFiled = (item: TableColumn) => {
  const data = findColumnByName(props.data.key);
  if (data) {
    data.selected.unshift(useCloned(item).cloned.value);
    data.unselected =
      data?.unselected.filter(e => {
        return e !== item;
      }) || [];
  }
};
const deleteFiled = (item: TableColumn) => {
  if (item.key === 'optional') {
    return;
  }
  const data = findColumnByName(props.data.key);
  if (data) {
    if (data.selected.length <= 5) {
      return;
    }
    data.unselected.unshift(useCloned(item).cloned.value);

    data.selected =
      data?.selected.filter(e => {
        return e !== item;
      }) || [];
  }
};

const reset = () => {
  const data = findColumnByName(props.data.key);
  if (data) {
    // @ts-ignore
    data.selected = data.raw.filter(e => e.default);
    data.unselected = data.raw;
  }
};
const hasSelected = computed(() => {
  const data = findColumnByName(props.data.key);
  return data?.selected || [];
});
const unselected = computed(() => {
  const data = findColumnByName(props.data.key);
  return data?.unselected || [];
});
</script>

<style lang="scss" scoped>
.column-setting {
  height: 100%;
  background: white;
  .tag {
    padding: 4px 8px;
    border: 1px solid #eee;
    color: #131313;
  }
}
</style>
