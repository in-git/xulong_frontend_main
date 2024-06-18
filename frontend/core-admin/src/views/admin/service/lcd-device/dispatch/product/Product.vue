<template>
  <div class="product">
    <a-card class="mb-8">
      <div class="flex justify-between">
        <div>选择区域</div>
        <div class="flex justify-between align-center">
          <div class="text-nowrap">
            {{ currentComponent?.name || "NULL" }}
          </div>
        </div>
      </div>
    </a-card>
    <a-card :title="t['商品列表']" class="head">
      <template #extra>
        <a-input-search
          v-model="query.goodsName"
          allow-clear
          @search="getList"
          @keydown.enter="getList"
        />
      </template>
      <div v-if="!!currentComponent.id">
        {{ selectedProductIds }}
        <a-table
          v-model:selectedKeys="selectedProductIds"
          class="mt-8"
          :loading="loading"
          :data="productList"
          :columns="formatColumns(columns, '商品信息')"
          row-key="goodsId"
          :row-selection="{
            type: 'radio'
          }"
          :pagination="{
            total: query.total,
            current: query.pageNum,
            pageSize: query.pageSize
          }"
          @select="onSelect"
          @cell-click="cellClick"
        >
        </a-table>
      </div>
      <a-empty v-else> 请选择商品 </a-empty>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import translate from "@/hook/useTranslate";
import { IQueryParams } from "@/interface/http/IAxios";
import { formatColumns } from "@/utils/form";
import { ref, watch } from "vue";
import { dispatchModal } from "../../data/form";
import columns from "../data/columns";
import { currentComponent, previewToggle, selectedProductIds } from "../data/data";

const t = translate("LCD设备");
const productList = ref<Goods[]>();

const loading = ref(false);
const query = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  goodsName: "",
  goodsId: "",
  orderByColumn: "goods_id",
  isAsc: "desc"
});

const cellClick = (item: Goods) => {
  currentComponent.value.productIds = [item.goodsId];
  selectedProductIds.value = [item.goodsId];
  previewToggle.value += 1;
};
const onSelect = (__: any, _: any, item: Goods) => {
  cellClick(item);
};
const getList = async () => {
  try {
    loading.value = true;
    const data = await listGoods(query.value);
    productList.value = data.rows;
    query.value.total = data.total;
    loading.value = false;
  } catch (error) {
    loading.value = false;
  }
};

watch(dispatchModal, () => {
  if (!dispatchModal) return;
  getList();
});
</script>

<style lang="scss" scoped>
.product {
  width: 400px;
}
</style>
