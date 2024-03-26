<template>
  <div class="resource-table px-8">
    <a-table table-layout-fixed :data="goodsData.data" :loading="loading" :columns="goodsColumns">
      <template #video>
        <icon-plus />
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
  </div>
</template>

<script setup lang="ts">
import { delGoods } from "@/api/service/goods/goods";
import InDelete from "@/views/admin/components/InDelete.vue";
import { Message } from "@arco-design/web-vue";
import { onMounted } from "vue";
import columns from "./columns";
import { editProduct, goodsData, loadGoods, loading } from "./data";

onMounted(async () => {
  await loadGoods();
});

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
</script>

<style lang="scss" scoped></style>
