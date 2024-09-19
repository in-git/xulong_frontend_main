<template>
  <div class="tag-selector">
    <a-card class="sticky top-0 z-10" :bordered="false" :body-style="{ padding: '1rem' }">
      <div class="flex flex-col gap-4">
        <div class="font-bold text-[1.5rem] flex justify-between items-center">
          <div>选择标签</div>
        </div>
        <a-input-search
          allow-clear
          placeholder="请输入标签代码"
          v-model:value="query.mediaId"
          @search="search"
        />
        <div>
          <a-pagination
            v-model:current="query.pageNum"
            :page-size="query.pageSize"
            :total="query.total"
            size="small"
            @change="onChange"
            responsive
            showLessItems
            showQuickJumper
            simple
          ></a-pagination>
        </div>
      </div>
    </a-card>

    <a-list
      size="small"
      :data-source="table.data"
      :loading="table.loading"
      :load-more="true"
      :pagination="false"
      class="p-2"
    >
      <template #renderItem="{ item }">
        <a-list-item
          class="cursor-pointer"
          @click="selectItem(item)"
          :class="{ active: item.mediaId === mediaId }"
        >
          <a-list-item-meta>
            <template #title>
              <span>{{ item.mediaId }}</span>
            </template>
            <template #description>
              <a-tag :bordered="false" v-for="(m, n) in item.label?.split(',')" :key="n">
                {{ m }}
              </a-tag>
            </template>
          </a-list-item-meta>
        </a-list-item>
      </template>
    </a-list>
  </div>
</template>

<script setup lang="ts">
import { mediaDeviceList, type Media } from '@/api/modules/lcd/lcd-device';
import { useQuery, useTable } from '@/hooks/table';

const query = useQuery<Media>();
const table = useTable<Media>();
query.value.label;
const props = defineProps<Partial<Media>>();

const mediaId = defineModel<string>('mediaId');
const modelValue = defineModel<Media>('modelValue');
const emit = defineEmits(['select']);

const getTags = async () => {
  table.value.loading = true;
  const { data } = await mediaDeviceList(query.value);
  query.value.total = data.total;
  table.value.data = data.rows;
  table.value.loading = false;
};

const onChange = (page: number, pageSize: number) => {
  query.value.pageSize = pageSize;
  query.value.pageNum = page;
  getTags();
};
const selectItem = (tag: Media) => {
  modelValue.value = tag;
  mediaId.value = tag.mediaId;
  emit('select', tag);
};

const search = () => {
  query.value.pageNum = 1;
  getTags();
};
onMounted(() => {
  query.value = Object.assign(query.value, props);
  getTags();
});
defineExpose<{
  loadData: () => any;
}>({
  loadData: getTags,
});
</script>

<style lang="scss" scoped>
:deep(.ant-list-item) {
  border: 1px solid transparent;
  border-radius: var(--radius);
}
.tag-selector {
  height: 100%;
  overflow-y: auto;
}
.active {
  outline: 1px solid var(--primary);
  background-color: var(--primary);
  * {
    color: white;
  }
}
</style>
