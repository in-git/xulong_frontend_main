<template>
  <div>
    <a-card :body-style="{ padding: '1rem 0' }" :bordered="false" class="text-[1.5rem]">
      <div class="flex flex-col gap-4">
        <div class="flex justify-between items-center">
          <span class="font-bold">{{ title }}</span>
          <slot></slot>
        </div>
        <a-input-search size="small" placeholder="请输入模版名称" allow-clear></a-input-search>
        <a-pagination
          v-if="query"
          v-model:current="query.pageNum"
          :total="query.total"
          :page-size="query.pageSize"
          @change="onChange"
          size="small"
        ></a-pagination>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import type { IQuery } from '@/api/config/types';

const query = defineModel<IQuery>('query');

const emit = defineEmits(['onChange']);
defineProps<{
  title: string;
}>();
const onChange = (page: number, pageSize: number) => {
  emit('onChange', page, pageSize);
};
</script>

<style lang="scss" scoped></style>
