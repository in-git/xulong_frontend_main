<template>
  <div class="category flex flex-col gr-4" v-if="showCategory">
    <div class="flex justify-between align-center">
      <div>分类列表</div>
      <div class="cursor-pointer">
        <IconClose @click="showCategory = false"></IconClose>
      </div>
    </div>

    <div class="toolbar">
      <a-popover position="bl" trigger="click" v-model:popup-visible="popover">
        <a-button size="mini">新增 <IconPlus /></a-button>
        <template #content>
          <a-input
            size="mini"
            placeholder="请输入分类名"
            v-model="categoryName"
          ></a-input>
          <div class="text-right">
            <a-button
              size="mini"
              @click="newItem"
              class="mt-8 w-100"
              type="primary"
              >确定</a-button
            >
          </div>
        </template>
      </a-popover>
    </div>
    <div class="list">
      <a-table
        :row-selection="{
          showCheckedAll: true,
          type: 'checkbox',
          onlyCurrent: false,
        }"
        row-key="categoryId"
        table-layout-fixed
        :data="categoryList"
        :columns="columns"
        v-model:selected-keys="selectKeys"
        :pagination="{
          pageSize: 10,
          current: query.current,
          total: query.total,
        }"
        @page-change="pageChange"
      >
        <template #actions="{ record }">
          <div class="text-center flex gc-4 justify-center">
            <a-button
              size="mini"
              class="mr-4"
              @click="select(record.categoryName)"
              >查询</a-button
            >
            <InDelete @ok="deleteItem(record)">
              <IconDelete />
            </InDelete>
          </div>
        </template>
      </a-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { showCategory, categoryList, columns, selectKeys } from "./category";
import {
  addCategory,
  deleteCategory,
  listCategory,
} from "@/api/service/goods/category";
import { onMounted } from "vue";
import InDelete from "../../components/InDelete.vue";
import { GoodsCategory } from "@/api/service/goods/types";
import { getResult } from "@/utils/form";
import { useEventBus } from "@vueuse/core";
const categoryName = ref<string>("");
const popover = ref();
const query = ref({
  pageSize: 10,
  total: 0,
  current: 1,
});

const bus = useEventBus<string>("submit");
const getList = async () => {
  const data = await listCategory({
    pageSize: 10,
    pageNum: query.value.current,
    orderByColumn: "create_time",
    isAsc: "desc",
  });
  query.value.total = data.total;
  categoryList.value = [];
  data.rows.forEach((e) => {
    categoryList.value.push(e);
  });
};
const deleteItem = async (item: GoodsCategory) => {
  const result = await deleteCategory([item.categoryId]);
  getResult(result, getList, categoryList.value);
};

const pageChange = (index: number) => {
  query.value.current = index;
  getList();
};
onMounted(() => {
  getList();
});
const newItem = async () => {
  popover.value = false;
  await addCategory({
    categoryName: categoryName.value,
  });
  getList();
};
const select = (name: string) => {
  bus.emit("refresh", name);
};
</script>

<style lang="scss" scoped>
@import "./category.scss";
</style>
