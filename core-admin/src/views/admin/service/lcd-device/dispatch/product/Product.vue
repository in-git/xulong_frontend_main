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
          :row-selection="{
            type: 'checkbox'
          }"
          :pagination="{
            total: query.total,
            current: query.pageNum,
            pageSize: query.pageSize
          }"
          @selection-change="selectionChange"
          @page-change="pageChange"
          @page-size-change="pageSizeChange"
          @select="onSelect"
          @cell-click="cellClick"
        >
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
import { Message } from "@arco-design/web-vue";
import { dispatchModal } from "../../data/form";
import columns from "../data/columns";
import { canvasConfig, currentGroup, previewToggle, selectedProductIds } from "../data/data";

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
const matchTheme = () => {
  const index = selectedProductIds.value.length;
  canvasConfig.value = currentGroup.value.items[index];
};
const selectionChange = (keys: any[]) => {
  if (selectedProductIds.value.length >= currentGroup.value.items.length) {
    keys.shift();
    selectedProductIds.value = keys;
  }
  previewToggle.value += 1;
  matchTheme();
};
const cellClick = (item: any) => {
  if (selectedProductIds.value.length >= currentGroup.value.items.length) {
    Message.warning(`超出最大数量`);
    return;
  }

  if (selectedProductIds.value.includes(item.goodsId)) {
    selectedProductIds.value = selectedProductIds.value.filter((e) => e !== item.goodsId);
  } else {
    selectedProductIds.value.push(item.goodsId);
  }
  previewToggle.value += 1;
  matchTheme();
};

const onSelect = (__: any, _: any, item: any) => {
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
