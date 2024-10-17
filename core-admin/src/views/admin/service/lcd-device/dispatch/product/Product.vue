<template>
  <div class="product">
    <a-card :title="t['商品列表']" class="head">
      <template #extra>
        <a-input-search
          v-model="query.goodsName"
          allow-clear
          @search="search"
          @keydown.enter="search"
        />
      </template>
      <div :key="updateKey">
        <a-table
          v-model:selected-keys="selectedProductIds"
          class="mt-8"
          :loading="loading"
          :data="productList"
          :columns="formatColumns(columns, '商品信息')"
          row-key="goodsId"
          :pagination="{
            total: query.total,
            current: query.pageNum,
            pageSize: query.pageSize
          }"
          @page-change="pageChange"
          @page-size-change="pageSizeChange"
          @row-click="cellClick"
        >
          <template #operational="{ record }">
            <a-badge v-if="selectedProductIds.includes(record.goodsId)" color="green"> </a-badge>
          </template>
        </a-table>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import translate from "@/hook/useTranslate";
import { IQuery } from "@/interface/http/IAxios";
import { formatColumns } from "@/utils/form";
import { ref, watch } from "vue";
import { dispatchModal } from "../../data/form";
import columns from "../data/columns";
import { currentGroup, groupIndex, previewToggle, selectedProductIds } from "../data/data";

const t = translate("LCD设备");
const productList = ref<Goods[]>();
const updateKey = ref(0);
const loading = ref(false);
const query = ref<IQuery>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  goodsName: "",
  goodsId: "",
  orderByColumn: "goods_id",
  isAsc: "desc"
});

const cellClick = (item: any) => {
  if (selectedProductIds.value.includes(item.goodsId)) {
    selectedProductIds.value = selectedProductIds.value.filter((e) => e !== item.goodsId);
  } else {
    selectedProductIds.value.push(item.goodsId);
  }

  const max = Math.max(...currentGroup.value.items.map((e) => e.groupsIndex));

  if (selectedProductIds.value.length > max) {
    selectedProductIds.value.shift();
  }
  groupIndex.value = selectedProductIds.value.length;
  previewToggle.value += 1;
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
const pageChange = (num: number) => {
  query.value.pageNum = num;
  getList();
};
const pageSizeChange = (num: number) => {
  query.value.pageSize = num;
  getList();
};

const search = () => {
  query.value.pageNum = 1;
  getList();
};
watch(dispatchModal, () => {
  // eslint-disable-next-line no-plusplus
  updateKey.value++;
  if (!dispatchModal.value) return;
  getList();
});
</script>

<style lang="scss" scoped>
.product {
  width: 400px;
}
</style>
