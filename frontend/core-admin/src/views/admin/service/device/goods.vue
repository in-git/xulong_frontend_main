<template>
  <div class="goods-list">
    <a-card :title="t['商品列表']" :loading="loading">
      <div class="flex gc-8 align-center">
        <span>{{ t["选择屏幕"] }}</span>
        <a-button
          v-for="(item, key) in goodsList"
          :key="key"
          :value="item.label"
          :type="currentScreen === item.label ? 'primary' : 'secondary'"
          @click="currentScreen = item.label"
        >
          <span class="label"> {{ item.label }} </span>
        </a-button>
      </div>
      <a-divider />
      <a-table
        v-model:selected-keys="selectedGoods"
        :data="goodsData"
        :columns="watchColumn"
        row-key="goodsId"
        size="mini"
        :scroll="{
          x: 320
        }"
        :pagination="{
          pageSize: query.pageSize,
          current: query.pageNum,
          total: query.total
        }"
        :row-selection="{ type: 'radio' }"
        @page-change="pageChange"
        @cell-click="cellClick"
        @select="onChange"
      >
        <template #optional>
          <div class="flex gc-4 justify-center">
            <a-link @click="editGoods()">
              <icon-edit />
            </a-link>
          </div>
        </template>
      </a-table>
      <template #extra>
        <a-input-search
          v-model="query.keyword"
          allow-clear
          :placeholder="`${t['商品名称']},${t['条形码']}`"
          @keydown.enter="search"
          @search="search"
        ></a-input-search>
      </template>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import { preview } from "@/api/service/priceTag/priceTag";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import { IQueryParams } from "@/interface/http/IAxios";
import { TableColumnData } from "@arco-design/web-vue";
import { onMounted, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { form } from "../priceTag/data/form";
import { goodsList, selectedGoods, showDispatch } from "./form";

const router = useRouter();

const currentScreen = ref("a");

const loading = ref(true);

const t = translate("价签管理");

const queryObject: IQueryParams = {
  pageNum: 1,
  pageSize: 20,
  total: 0,
  orderByColumn: "goods_id",
  keyword: "",
  isAsc: "desc",
  mType: [0, 1, 2, 3, 4]
};

const query = ref({
  ...queryObject
});

const columns: Array<TableColumnData> = [
  { title: "商品名称", dataIndex: "goodsName" },
  { title: "零售价", dataIndex: "retailPrice" },
  {
    title: t.value["操作"],
    dataIndex: "optional",
    slotName: "optional",
    align: "center",
    fixed: "right"
  }
];

const watchColumn = useTranslateTable("商品信息", columns);
const goodsData = ref<Array<Goods>>([]);

const selectGoods = async (item: Goods) => {
  selectedGoods.value = [];
  if (goodsList.value.length === 0 || !goodsList.value) {
    goodsList.value = [
      {
        label: "a",
        value: ""
      }
    ];
  }
  goodsList.value = (goodsList.value || []).map((e) => {
    if (e.label === currentScreen.value) {
      e.value = item.goodsId;
    }
    return e;
  });
  form.value.goodsList = goodsList.value;
  selectedGoods.value.push(item.goodsId);
  const { data } = await preview({
    goodsList: goodsList.value,
    templateId: form.value.templateId,
    tagCode: form.value.tagCode
  });
  form.value.imgSrc = data;
};

const cellClick = (object: any) => {
  selectGoods(object);
};

const getList = async () => {
  loading.value = true;
  const { rows, total } = await listGoods(query.value);
  goodsData.value = rows;
  query.value.total = total;
  loading.value = false;
};
const onChange = (_: any, data: any, record: any) => {
  selectGoods(record);
};
onMounted(async () => {
  await getList();
});

const editGoods = () => {
  router.push({
    path: "/goods"
  });
};

/**
 * 注释: 改变页码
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

watch(showDispatch, () => {
  query.value.goodsName = "";
  getList();
  goodsList.value = form.value.goodsList!;
  currentScreen.value = "a";
});
</script>

<style lang="scss" scoped>
.goods-list {
  width: 400px;
  height: 100%;
  overflow: hidden;
  overflow-y: auto;
}
.label {
  text-transform: uppercase;
}
</style>
../priceTag/data/form
