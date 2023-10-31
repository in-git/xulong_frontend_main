<template>
  <div class="category flex flex-col gr-4" v-if="showCategory" ref="target">
    <div class="flex justify-between align-center">
      <div>{{ t['分类列表'] }}</div>
      <div class="cursor-pointer">
        <IconClose @click="showCategory = false"></IconClose>
      </div>
    </div>

    <div class="toolbar">
      <a-popover position="bl" trigger="click" v-model:popup-visible="popover">
        <a-button size="mini">   {{ tc['新增'] }} <IconPlus /></a-button>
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
            >
              {{ tc['确定'] }}
            </a-button>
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
          pageSize: query.pageSize,
          current: query.current,
          total: query.total,
        }"
        @page-change="pageChange"
      >
        <template #actions="{ record }">
          <div class="text-center flex gc-4 justify-center">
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
import { GoodsCategory } from "@/api/service/goods/types";
import { onClickOutside } from "@vueuse/core";
import { Message } from "@arco-design/web-vue";
import translate from '@/hook/useTranslate';
import InDelete from '@/views/admin/components/InDelete.vue';


const t = translate("商品信息");
const tc = translate("公共模块");
const categoryName = ref<string>("");
const target = ref();
const popover = ref();
const query = ref({
  pageSize: 10,
  total: 0,
  current: 1,
});

const getList = async () => {
  const data = await listCategory({
    pageSize: query.value.pageSize,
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
  const { msg, code } = await deleteCategory([item.categoryId]);
  console.log(msg);
  if (code == 200) {
    Message.success(msg);
  } else {
    Message.warning(msg);
  }
  getList();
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
  categoryName.value = "";
  getList();
};
onClickOutside(target, (e) => {
  const target = e.target as HTMLElement;
  if (!target.closest(".arco-trigger-popup")) {
    showCategory.value = false;
  }
});
</script>

<style lang="scss" scoped>
@import "./category.scss";
</style>
