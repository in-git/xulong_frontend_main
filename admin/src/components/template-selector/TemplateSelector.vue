<template>
  <div class="template">
    <a-card :bordered="false" class="sticky top-0 z-10" :body-style="{ padding: '1rem' }">
      <div class="font-bold text-[1.5rem] flex justify-between items-center">
        <div>选择模版</div>
        <div>
          <div class="system__icon" v-if="column === 1" @click="column = 2">
            <TableOutlined />
          </div>
          <div class="system__icon" v-else @click="column = 1">
            <UnorderedListOutlined />
          </div>
        </div>
      </div>
      <div class="mt-4">
        <a-input-search
          allow-clear
          v-model:value="query.templateName"
          @search="search"
        ></a-input-search>
      </div>
      <div class="mt-4">
        <a-pagination
          v-model:current="templateQuery.pageNum"
          :page-size="templateQuery.pageSize"
          :total="templateQuery.total"
          size="small"
          @change="onChange"
        ></a-pagination>
      </div>
    </a-card>

    <ul class="grid gap-4 pt-4" :class="[`grid-cols-${column}`]">
      <li
        v-for="item in table.data"
        :key="item.templateId"
        :class="{ active: current === item.templateId }"
        class="cursor-pointer"
        @click="selectItem(item)"
      >
        <a-card :body-style="{ padding: '1rem' }">
          <template #cover>
            <XImage style="object-fit: contain" :height="96" :src="item.imgSrc"></XImage>
          </template>
          <a-card-meta :title="item.templateName || '无标题'">
            <template #description>
              <div class="flex gap-2 items-center flex-nowrap text-nowrap">
                {{ item.resolutionDesc }}
                <a-divider type="vertical"></a-divider>
                {{ item.resolutionWidth }} x {{ item.resolutionHeight }}
              </div>
            </template>
          </a-card-meta>
        </a-card>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import type { IQuery } from '@/api/config/types';
import { listTemplate, type ITemplate } from '@/api/modules/esl/template';
import { useQuery, useTable } from '@/hooks/table';

const props = defineProps<{
  query: IQuery<ITemplate>;
}>();

const current = defineModel<string>('id');

const emit = defineEmits(['select']);

const templateQuery = useQuery<ITemplate>();
const column = ref(2);
const table = useTable<ITemplate>();

const getList = async () => {
  try {
    table.value.loading = true;
    const { data } = await listTemplate(templateQuery.value);
    templateQuery.value.total = data.total;
    table.value.data = data.rows;
    table.value.loading = false;
  } catch (error) {
    table.value.loading = false;
  }
};
const search = () => {
  templateQuery.value.pageNum = 1;
  getList();
};
const selectItem = (item: ITemplate) => {
  emit('select', item);
  current.value = item.templateId!;
};

const onChange = (page: number, pageSize: number) => {
  templateQuery.value.pageSize = pageSize;
  templateQuery.value.pageNum = page;
  getList();
};
onMounted(() => {
  templateQuery.value = props.query;
  getList();
});
</script>

<style lang="scss" scoped>
:deep(.ant-card) {
  box-shadow: none;
  border-radius: 0;
  overflow: hidden;
}
.template {
  width: 360px;
  height: 100%;
  overflow-y: auto;
  li {
    border: 1px solid transparent;
    border-radius: var(--radius);
    overflow: hidden;
  }

  :deep(.ant-card-body) {
    border-top: 1px solid var(--border-color);
  }
}
.active {
  background: var(--primary);
  border: 1px solid var(--primary);
}
</style>
