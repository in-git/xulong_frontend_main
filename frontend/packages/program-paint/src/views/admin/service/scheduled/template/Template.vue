<template>
  <div>
    <a-card title="选择模板">
      <div class="flex gc-8">
        <div class="flex-1">
          <a-table :data="tableData" :columns="tagColumns">
            <template #count="{ record }">
              {{ record.count }}
            </template>
          </a-table>
        </div>
        <div class="flex-1">
          <a-card>
            <ul class="list flex flex-col gr-4">
              <li
                v-for="(item, key) in templateList"
                :key="key"
                class="flex"
                v-show="item.options"
              >
                <div class="text-nowrap">
                  {{ item.desc }}
                </div>
                <a-select :options="item.options"></a-select>
              </li>
            </ul>
          </a-card>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { TableColumnData } from "@arco-design/web-vue";
import {  ref, } from "vue";
import { Statistics } from '../types';
import { templateList } from './data';



const tagColumns: TableColumnData[] = [
  {
    title: "价签尺寸",
    dataIndex: "desc",
  },
  {
    title: "数量",
    dataIndex: "count",
    slotName: "count",
  },
];

/* 模板列表 */


/* 统计数据 */
const tableData = ref<Statistics[]>([]);

</script>

<style lang="scss" scoped></style>
