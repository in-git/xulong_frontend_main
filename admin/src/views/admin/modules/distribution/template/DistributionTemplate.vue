<template>
  <a-card
    :bordered="false"
    class="template"
    :body-style="{ padding: '0 1rem', height: '100%', overflowY: 'auto' }"
    :loading="table.loading"
  >
    <DistributionHead
      title="选择模版"
      v-model:query="query"
      @on-change="onChange"
      class="border-b sticky top-0 z-10"
    >
      <div class="system__icon" v-if="column === 1" @click="column = 2">
        <TableOutlined />
      </div>
      <div class="system__icon" v-else @click="column = 1">
        <UnorderedListOutlined />
      </div>
    </DistributionHead>
    <ul class="grid gap-4 pt-4" :class="[`grid-cols-${column}`]">
      <li
        v-for="item in table.data"
        :key="item.templateId"
        :class="{ active: distributionConfig.templateId === item.templateId }"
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
  </a-card>
</template>

<script setup lang="ts">
import { listTemplate, type ITemplate } from '@/api/modules/esl/template';
import { useQuery, useTable } from '@/hooks/table';
import { distributionConfig } from '../data/data';
import { TableOutlined } from '@ant-design/icons-vue';
import DistributionHead from '../components/DistributionHead.vue';

const column = ref(1);
const table = useTable<ITemplate>();

const query = useQuery<ITemplate>({
  templateName: '',
});
const getList = async () => {
  try {
    table.value.loading = true;
    const { data } = await listTemplate(query.value);
    query.value.total = data.total;
    table.value.data = data.rows;
    table.value.loading = false;
  } catch (error) {
    table.value.loading = false;
  }
};

const selectItem = (item: ITemplate) => {
  distributionConfig.value.templateId = item.templateId!;
};

const onChange = (page: number, pageSize: number) => {
  query.value.pageSize = pageSize;
  query.value.pageNum = page;
  getList();
};
onMounted(() => {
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
  max-width: 500px;
  li {
    border: 1px solid transparent;
    border-radius: var(--radius);
    overflow: hidden;
  }
  min-width: 300px;
  :deep(.ant-card-body) {
    border-top: 1px solid var(--border-color);
  }
}
.active {
  background: var(--primary);
  border: 1px solid var(--primary);
}
</style>
