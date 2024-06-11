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
      <div v-if="!!currentComponent">
        <a-table
          v-model:selected-keys="currentComponent.productIds"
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
import { dispatchModal, form } from "../../data/form";
import columns from "../data/columns";
import { currentComponent, productId } from "../data/data";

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
  const ids: any[] = form.value.goodsList;
  if (ids) {
    // eslint-disable-next-line prefer-destructuring
    productId.value = [ids[0].value];
  }
  getList();
});
</script>

<style lang="scss" scoped>
.product {
  width: 400px;
}
</style>
