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
      row-key="fieldId"
      :pagination="{
        pageSize: goodsQuery.pageSize,
        total: goodsQuery.total,
        current: goodsQuery.pageNum,
        showJumper: true,
        showPageSize: true,
        showTotal: true
      }"
      @page-change="pageChange"
      @page-size-change="pageSizeChange"
    >
      <template #video>
        <a-button @click="visible = true">
          <icon-plus />
        </a-button>
      </template>
      <template #imageSrc>
        <icon-plus />
      </template>
      <template #optional="{ record }">
        <a-button>同步商品素材</a-button>
        <a-button type="text" @click="editProduct(record.goodsId)">编辑</a-button>
        <InDelete @ok="del(record.goodsId)">
          <a-button status="danger" type="text">删除</a-button>
        </InDelete>
      </template>
    </a-table>

    <FileSelector v-model:visible="visible" :max="1" />
  </div>
</template>

<script setup lang="ts">
import { delGoods } from "@/api/service/goods/goods";
import FileSelector from "@/views/admin/components/file-selector/FileSelector.vue";
import InDelete from "@/views/admin/components/InDelete.vue";
import { Message } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";
import columns from "./columns";
import { editProduct, goodsData, goodsQuery, loadGoods, loading } from "./data";

onMounted(async () => {
  await loadGoods();
});

const visible = ref(false);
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
