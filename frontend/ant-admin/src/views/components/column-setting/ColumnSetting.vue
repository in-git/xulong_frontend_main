<template>
  <div class="column-setting">
    <div class="config p-12">
      <a-flex justify="space-between" class="mb-24" :align="'center'">
        <h4 class="text-bold text-18 flex flex-s h-100">
          Selected
          <a-tag class="ml-12">{{ hasSelected.length }}</a-tag>
        </h4>
        <a-button type="link" danger>
          <template #icon>
            <UndoOutlined />
          </template>
          Reset
        </a-button>
      </a-flex>

      <a-flex wrap="wrap" :gap="4">
        <a-tag @close="deleteFiled(item)" v-for="(item, key) in hasSelected" :key="key" closable>
          {{ item.title }}
        </a-tag>
      </a-flex>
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
const columnStore = useColumnsStore();

const props = defineProps<{
  data: {
    key: SystemModule;
    columns: TableColumn[];
  };
}>();
onMounted(() => {
  const isExist = findColumnByName(props.data.key);
  if (!isExist) {
    const { key, columns } = props.data;
    columnStore.$state.data.push({
      key,
      unselected: [],
      selected: columns,
      raw: columns,
    });
  }
});
const addFiled = (item: TableColumn) => {
  const data = findColumnByName(props.data.key);
  if (data) {
    data.selected.unshift(item);
    data.unselected =
      data?.unselected.filter(e => {
        return e !== item;
      }) || [];
  }
};
const deleteFiled = (item: TableColumn) => {
  const data = findColumnByName(props.data.key);
  if (data) {
    data.unselected.unshift(item);
    data.selected =
      data?.selected.filter(e => {
        return e !== item;
      }) || [];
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
}
</style>
