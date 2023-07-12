<template>
  <div class="goods-list">
    <a-card :title="t['商品列表']">
      <a-table
        :data="goodsData"
        :columns="watchColumn"
        row-key="goodsId"
        v-model:selectedKeys="selectedKeys"
        size="large"
        :scroll="{y:'740px'}"
        v-bind="tableConfig"
        @page-change="pageChange"
        @cell-click="cellClick"
        :pagination="{
          pageSize: query.pageSize,
          current: query.pageNum,
          total: query.total,
        }"
      >
        <template #optional="{ record }">
          <div class="flex gc-4 justify-center">
            <a-button size="mini" @click="editGoods()" shape="circle">
              <icon-edit />
            </a-button>
            <a-button
              size="mini"
              :status="record.goodsId !== form.goodsId ? 'normal' : 'success'"
              @click="selectGoods(record)"
              shape="circle"
            >
              <icon-check />
            </a-button>
          </div>
        </template>
      </a-table>
      <template #extra>
        <a-input-search
          @keydown.enter="search"
          :placeholder="t['商品名称']"
          v-model="query.goodsName"
          @search="search"
          size="mini"
        ></a-input-search>
      </template>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { TableColumnData } from "@arco-design/web-vue";
import { onMounted,watch } from "vue";
import { ref } from "vue";
import { form } from "./form";
import { clickTplPreviewWithGoods } from "@/api/service/device/device";
import useTableConfig from "@/hook/useTableConfig";
import { useRouter } from "vue-router";
const router = useRouter();
const t = translate("绑定下发");
const query = ref({
  pageNum: 1,
  pageSize: 20,
  total: 0,
  orderByColumn: "goods_id",
  goodsName: "",
  isAsc: "desc",
});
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
/**
 * todo:
 *
 * */
const cellClick = (object: any) => {
  selectGoods(object)
};
const { tableConfig, selectedKeys } = useTableConfig(columns);
const watchColumn = useTranslateTable("商品信息", columns);
const goodsData = ref<Array<Goods>>([]);

const selectGoods = (item: Goods) => {
  selectedKeys.value = [];
  form.value.goodsId = item.goodsId;
  selectedKeys.value.push(item.goodsId);
  clickTplPreviewWithGoods({
    goodsId: form.value.goodsId,
    templateId: form.value.templateId,
  }).then((res) => {
    form.value.imgSrc = res.data;
  });
};
onMounted(() => {
  getList();
});
watch(form,()=>{
  query.value.goodsName = "";
  getList()
})
/**
 * todo:
 *
 * */
const editGoods = () => {
  router.push({
    path: "/home",
    query: {
      module: "goods",
    },
  });
};
/**
 * todo:
 *
 * */
const getList = () => {
  listGoods(query.value).then((res) => {
    goodsData.value = res.rows;
    query.value.total = res.total;
  });
};
/**
 * todo: 改变页码
 *
 * */
const pageChange = (index: number) => {
  query.value.pageNum = index;
  getList();
};

const search = () => {
  query.value.pageNum = 1;
  getList();
};
</script>

<style lang="scss" scoped>
.goods-list {
  width: 400px;
}
</style>
