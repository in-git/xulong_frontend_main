<template>
  <div class="goods-list">
    <a-card title="商品">
      <a-table :data="goodsData" :columns="watchColumn">
        <template #optional>
          <a-button size="mini">选择</a-button>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import { useTranslateTable } from "@/hook/useTranslate";
import { TableColumnData } from "@arco-design/web-vue";
import { onMounted } from "vue";
import { ref } from "vue";
const columns: Array<TableColumnData> = [
  { title: "商品名称", dataIndex: "goodsName" },
  { title: "零售价", dataIndex: "retailPrice" },
  { title: "会员价", dataIndex: "memberPrice" },
  {
    title: "操作",
    dataIndex: "optional",
    slotName: "optional",
    align: "center",
  },
];

const watchColumn = useTranslateTable("商品信息", columns);
const goodsData = ref<Array<Goods>>([]);
onMounted(() => {
  listGoods().then((res) => {
    goodsData.value = res.rows;
  });
});
</script>

<style lang="scss" scoped>
.goods-list {
  width: 400px;
}
</style>
