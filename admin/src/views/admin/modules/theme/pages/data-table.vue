<template>
  <div>
    <DataHead />
    <a-card class="mt-4">
      <ul class="grid grid-cols-6 gap-4">
        <li v-for="item in table.data">
          <a-card>
            <template #cover>
              <XImage :src="item.imgSrc"></XImage>
            </template>
            <a-card-meta :description="item.category" :title="item.themeName"></a-card-meta>
          </a-card>
        </li>
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { formatColumns } from '@/utils/common/common';
import { columnsRef } from '../data/columns';
import { list, edit, remove } from '../data/curd';
import { query, table } from '../data/data';
import { form } from '../data/form';
import { useArrayFilter } from '@vueuse/core';
import type { TablePaginationConfig } from 'ant-design-vue';
import type { FilterValue, SorterResult } from 'ant-design-vue/es/table/interface';
import DataHead from './data-head.vue';
/* 行事件 */

const computedColumns = computed(() => columnsRef.value);
</script>

<style lang="scss" scoped></style>
