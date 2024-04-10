<template>
  <div class="resource-table px-8">
    <a-table
      v-model:selectedKeys="goodsData.selectedKeys"
      table-layout-fixed
      :data="goodsData.data"
      :loading="loading"
      :columns="goodsColumns"
      :bordered="false"
      size="medium"
      :scroll="{ y: '760px' }"
      page-position="bottom"
      row-key="goodsId"
      :pagination="{
        pageSize: goodsQuery.pageSize,
        total: goodsQuery.total,
        current: goodsQuery.pageNum,
        showJumper: true,
        showPageSize: true,
        showTotal: true
      }"
      :row-selection="{
        selectedRowKeys: goodsKeys
      }"
      @cell-click="cellClick"
      @page-change="pageChange"
      @page-size-change="pageSizeChange"
    >
      <template #video>
        <a-button @click="videoVisible = true">
          <icon-plus />
        </a-button>
      </template>

      <template #goodsPhoto="{ record }">
        <div @click="photoVisible = true">
          <a-image v-if="record.goodsPhoto" height="60" :src="record.goodsPhoto"></a-image>
          <a-button v-else>
            <icon-plus />
          </a-button>
        </div>
      </template>

      <template #optional="{ record }">
        <a-button>同步商品素材</a-button>
        <a-button type="text" @click="editProduct(record.goodsId)">编辑</a-button>
        <InDelete @ok="del(record.goodsId)">
          <a-button status="danger" type="text">删除</a-button>
        </InDelete>
      </template>
    </a-table>

    <FileSelector v-model:visible="photoVisible" type="0" :max="1" @change="setPhoto" />
    <FileSelector v-model:visible="videoVisible" type="1" :max="1" />
  </div>
</template>

<script setup lang="ts">
import { delGoods, updateGoods } from "@/api/service/goods/goods";
import { Library } from "@/api/service/library/types";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";
import InDelete from "@/views/admin/components/InDelete.vue";
import { Message } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";
import columns from "./columns";
import {
  cellClick,
  editProduct,
  goodsData,
  goodsKeys,
  goodsQuery,
  loadGoods,
  loading
} from "./data";

onMounted(async () => {
  await loadGoods();
});
const setPhoto = async (library: Library[]) => {
  const src = library[0].uri;
  if (src && goodsData.value.current) {
    goodsData.value.current.goodsPhoto = src;
    const data = await updateGoods(goodsData.value.current);
    if (data.code === 200) {
      Message.success(data.msg);
    }
  }
};
const photoVisible = ref(false);
const videoVisible = ref(false);

const del = async (id: string) => {
  const { msg } = await delGoods([id]);
  await loadGoods();
  Message.success(msg);
};

const goodsColumns = columns.map((e) => {
  e.ellipsis = true;
  e.slotName = e.dataIndex;
  e.align = "center";
  return e;
});

const pageChange = (index: number) => {
  goodsQuery.value.pageNum = index;
  loadGoods();
};

const pageSizeChange = (size: number) => {
  goodsQuery.value.pageSize = size;
  loadGoods();
};
</script>

<style lang="scss" scoped></style>
