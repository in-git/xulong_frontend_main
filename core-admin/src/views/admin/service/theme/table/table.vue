<template>
  <div>
    <TableHead />
    <a-card class="mt-8">
      <ul class="flex g-4 w-100 grid list">
        <li
          v-for="(item, key) in table.data"
          :key="key"
          class="h-100 card"
          @click="selectTheme(item)"
        >
          <a-card>
            <template #cover>
              <img
                v-if="item.items[0].background"
                style="object-fit: contain"
                :height="120"
                :src="item.items[0].background"
              />
              <a-empty v-else style="height: 120px" />
            </template>
            <a-card-meta :title="item.name" :description="item.groupId"></a-card-meta>
            <template #actions>
              <a-button @click="create(item)">创建</a-button>
            </template>
          </a-card>
        </li>
      </ul>
    </a-card>
    <Group v-if="currentTheme" v-model:visible="visible" :data="currentTheme"></Group>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { onMounted, ref } from "vue";
import { LcdThemeResponse } from "@/api/service/theme/types";
import { list } from "../data/curd";
import { query, table } from "../data/table";
import { themForm } from "../data/form";
import TableHead from "./TableHead.vue";
import Group from "./Group.vue";

const currentTheme = ref();
const tc = translate("公共模块");
const visible = ref(false);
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

const create = (item: LcdThemeResponse) => {
  themForm.value.groupsId = item.groupId;
};
const selectTheme = (item: LcdThemeResponse) => {
  visible.value = true;
  currentTheme.value = item;
};
</script>

<style lang="scss" scoped>
.card {
  height: fit-content;
}
.list {
  grid-template-columns: repeat(auto-fill, 15%);
  place-content: center;
  gap: 12px;
}
</style>
