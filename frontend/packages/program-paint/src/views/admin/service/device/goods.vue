<template>
  <div class="goods-list">
    <a-card :title="t['商品']">
      <a-table
        :data="goodsData"
        :columns="watchColumn"
        row-key="goodsId"
        v-model:selectedKeys="selectedKeys"
        size="large"
        v-bind="tableConfig"
      >
        <template #optional="{ record }">
          <a-button size="mini" @click="selectGoods(record)" shape="circle">
            <icon-check />
          </a-button>
        </template>
      </a-table>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { TableColumnData } from "@arco-design/web-vue";
import { onMounted } from "vue";
import { ref } from "vue";
import { form } from "./form";
import { clickTplPreviewWithGoods } from "@/api/service/device/device";
import useTableConfig from "@/hook/useTableConfig";
const t = translate("绑定下发");
const columns: Array<TableColumnData> = [
  { title: "商品名称", dataIndex: "goodsName" },
  { title: "零售价", dataIndex: "retailPrice" },
  {
    title: t.value["操作"],
    dataIndex: "optional",
    slotName: "optional",
    align: "center",
  },
];

const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig(columns);
const watchColumn = useTranslateTable("商品信息", columns);
const goodsData = ref<Array<Goods>>([]);
/**
 * todo:
 *
 * */
const selectGoods = (item: Goods) => {
  selectedKeys.value = [];
  form.value.goodsId = item.goodsId;
  selectedKeys.value.push(item.goodsId);
  clickTplPreviewWithGoods(form.value).then((res) => {
    form.value.imgSrc = res.data;
    console.log(form.value.imgSrc);
  });
};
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
