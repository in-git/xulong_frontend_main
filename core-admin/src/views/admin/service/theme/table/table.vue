<template>
  <div>
    <TableHead />
    <div>
      <ul class="flex g-4">
        <li v-for="(item, key) in table.data" :key="key">
          <a-card>
            <template #cover>
              <img :src="item.background" />
            </template>
          </a-card>
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { formatColumns } from "@/utils/form";
import { onMounted } from "vue";
import { isSelf } from "@/utils/perm";
import columns from "../data/column";
import { del, edit, list } from "../data/curd";
import { keys, query, table } from "../data/table";
import TableHead from "./TableHead.vue";

const tc = translate("公共模块");
onMounted(async () => {
  await list();
});
const pageChange = (page: number) => {
  query.value.pageNum = page;
  list();
};
const pageSizeChange = (pageSize: number) => {
  query.value.pageNum = pageSize;
  list();
};
</script>

<style lang="scss" scoped></style>
