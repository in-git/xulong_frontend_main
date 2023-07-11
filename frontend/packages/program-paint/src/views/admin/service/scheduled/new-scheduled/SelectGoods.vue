<template>
  <div>
    <div class="text-16 px-12 pt-24 flex justify-between align-center">
      <span>选择商品</span>
      <a-input-search
        style="width: 200px"
        size="mini"
        placeholder="请输入商品名称"
        v-model="goodsQuery.goodsName"
        @search="search"
      ></a-input-search>
    </div>
    <a-divider />
    <a-card :bordered="false">
      <a-table
        v-model:selected-keys="form.goods"
        :row-selection="{
          type: 'checkbox',
          showCheckedAll: true,
          onlyCurrent: false,
        }"
        size="mini"
        :columns="goodColumns"
        :data="tableData"
        row-key="goodsId"
        @page-size-change="pageChange"
        @page-change="pageChange"
        :pagination="{
          total: goodsQuery.total,
          current: goodsQuery.pageNum,
          pageSize: goodsQuery.pageSize,
        }"
      >
        <template #actions>
          <a-button size="mini" shape="circle">
            <IconCheck />
          </a-button>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import { onMounted, ref, watch } from "vue";
import { goodColumns } from "../columns";
import { form } from "../index";

const tableData = ref<Goods[]>([]);
const goodsQuery = ref({
  total: 0,
  pageNum: 1,
  pageSize: 20,
  goodsName: "",
});
/**
 * todo:
 *
 * */
const getGoods = () => {
  listGoods(goodsQuery.value).then((res) => {
    tableData.value = res.rows;
    goodsQuery.value.total = res.total;
  });
};
const pageChange = (index: number) => {
  console.log(index);
  goodsQuery.value.pageNum = index;
  getGoods();
};
onMounted(() => {
  getGoods();
});
/**
 * todo:
 *
 * */
const search = () => {
  goodsQuery.value.pageNum = 1;
  getGoods();
};
</script>

<style lang="scss" scoped></style>
