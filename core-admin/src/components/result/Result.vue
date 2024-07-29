<template>
  <div>
    <div class="flex gc-8">
      <a-card class="flex-1">
        <a-statistic
          :title="t['成功']"
          :value="props.suc"
          animation
          :value-style="{ color: '#0fbf60' }"
        >
        </a-statistic>
      </a-card>
      <a-card class="flex-1">
        <a-statistic :title="t['总数']" :value="props.sum" show-group-separator> </a-statistic>
      </a-card>
      <a-card class="flex-1">
        <a-statistic
          :title="t['失败']"
          :value="props.unknown"
          show-group-separator
          :value-style="{ color: 'red' }"
        >
        </a-statistic>
      </a-card>
      <a-card class="flex-1">
        <a-statistic
          :title="t['无权限']"
          :value="props.exists"
          show-group-separator
          :value-style="{ color: 'orange' }"
        >
        </a-statistic>
      </a-card>
    </div>
    <a-divider>{{ t["错误原因"] }}</a-divider>
    <a-table :data="props.tips" :columns="errorColumns"></a-table>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { TableColumnData } from "@arco-design/web-vue";
import { ExcelResult } from "./types";

const t = translate("价签管理");

const errorColumns: TableColumnData[] = [
  { title: t.value["门店名称"], dataIndex: "name", align: "center" },
  { title: t.value["错误原因"], dataIndex: "msg", align: "center" },
  { title: t.value["行号"], dataIndex: "index", align: "center" }
];

type Result = {
  suc: number;
  total: number;
  unknown: number;
  exists: number;
  tips: [];
};
const props = defineProps<ExcelResult>();
</script>

<style lang="scss" scoped></style>
