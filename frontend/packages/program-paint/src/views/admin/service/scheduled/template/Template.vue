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
import { templateQuery } from "@/api/service/template/template";
import { TableColumnData } from "@arco-design/web-vue";
import { useCloned } from "@vueuse/core";
import { onMounted, ref, watch } from "vue";
import { goodsList, selectedKeys } from "..";

const getCount = (record: Statistics) => {
  let result = 0;
  return result;
};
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
const templateList = ref();

type Statistics = {
  desc: string;
  resolutionId: string;
  count: number;
};
/* 统计数据 */
const tableData = ref<Statistics[]>([]);
const getTemplateList = async () => {
  const result = await templateQuery(0);
  templateList.value = result.data;
  result.data.forEach(
    (e: { desc: string; options: any; resolutionId: string }) => {
      if (e.options) {
        tableData.value.push({
          desc: e.desc,
          resolutionId: e.resolutionId,
          count: 0,
        });
      }
    }
  );
};
onMounted(() => {
  getTemplateList();
});
</script>

<style lang="scss" scoped></style>
