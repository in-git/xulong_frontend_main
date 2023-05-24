<template>
  <div class="p-16">
    <div class="flex justify-between">
      <div>
        <a-button type="primary" @click="newAddly">{{ tc["新增"] }}</a-button>
      </div>
      <div class="flex align-center">
        <GlobalFilter
          v-model:query="query"
          @ok="getList"
          :order-list="orderOptions"
        >
        <a-input-search
          size="small"
          search-button
          v-model="query.goodsName"
          @search="getList"
          @keydown.enter="getList"
        />

        <a-button size="small" @click="refresh">
          <IconRefresh />
        </a-button>
          <a-row :align="'center'">
            <a-col :span="8"> {{ t["每页数量"] }} </a-col>
            <a-col :span="16">
              <a-radio-group
                size="mini"
                v-model="query.pageSize"
                direction="horizontal"
              >
                <a-radio :value="10 * item" v-for="item in 3" :key="item">
                  {{ 10 * item }}
                </a-radio>
              </a-radio-group>
            </a-col>
          </a-row>
        </GlobalFilter>
      </div>
      <div>
        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
    </div>
    <a-divider></a-divider>
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      style="height: 720px"
      :columns="watchColumn"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      :scroll="{ x: '120%' }"
      row-key="goodsId"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
      }"
    >
      <template #optional="{ record }">
        <div class="flex gc-4 justify-center">
          <InDelete @ok="delByIds(record.goodsId)" shape="circle" size="mini">
            <IconDelete />
          </InDelete>
          <a-button shape="circle" size="mini" @click="editItem(record)">
            <IconEdit />
          </a-button>
        </div>
      </template>
    </a-table>
    <a-modal
      v-model:visible="form.modal"
      :draggable="true"
      :title="tc['操作']"
      :mask-closable="false"
      width="700px"
    >
      <a-tabs default-active-key="1" style="min-height: 400px" size="small">
        <a-tab-pane key="1" :title="t['基础字段']">
          <static-form />
        </a-tab-pane>
        <a-tab-pane key="2" :title="t['拓展字段']">
          <extends-form />
        </a-tab-pane>
      </a-tabs>
      <template #footer>
        <a-button @click="submit">{{ t["保存"] }}</a-button>
      </template>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import columns from "./columns";
import { Message } from "@arco-design/web-vue";
import {
  addGoods,
  delGoods,
  findGoodsExpandFields,
  getGoods,
  listGoods,
  updateGoods,
} from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import StaticForm from "./static-form.vue";
import ExtendsForm from "./extends-form.vue";
import { form, keywordOptions, orderOptions } from "./form";
import { getResult, resetForm } from "@/utils/form";
import GlobalFilter from "../../components/GlobalFilter.vue";
import GlobalSearch from "../../components/GlobalSearch.vue";
const watchColumn = useTranslateTable("商品信息", columns);
const t = translate("商品信息");
const tc = translate("公共模块");
const { rowSelection, selectedKeys, comTableConfig } = useTableConfig([]);
const tableData = ref([] as Array<Goods>);
const query = ref({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  orderByColumn: "create_time",
  goodsName: "",
  isAsc: "desc",
});

function getList() {
  listGoods({
    ...query.value,
  }).then((res) => {
    tableData.value = res.rows;
    query.value.total = res.total;
  });
}

onMounted(() => {
  getList();
});
function pageChange(index: number) {
  query.value.pageNum = index;
  getList();
}
/**
 * todo: 新增
 *
 * */
const newAddly = () => {
  resetForm(form.value);
  form.value.modal = true;
  findGoodsExpandFields().then((res) => {
    form.value.expands = res.data;
  });
};
async function delByIds(id: string) {
  let ids = [];
  if (id) {
    ids = [id];
  } else {
    ids = selectedKeys.value;
  }
  const result = await delGoods(ids);
  if (result.code === 200) {
    Message.success(result.msg);
    getList();
  }
}

/**
 * todo: 编辑
 *
 * */
const editItem = async (item: Goods) => {
  form.value.modal = true;
  const res = await getGoods(item.goodsId);

  form.value = {
    ...res.data,
    modal: true,
  };
};
/**
 * todo: 保存
 *
 * */
const submit = async () => {
  if (form.value.goodsId) {
    const res = await updateGoods(form.value);
    getResult(res, getList, form.value);
  } else {
    const res = await addGoods(form.value);
    getResult(res, getList, form.value);
  }
};

/**
 * todo:
 *
 * */
const refresh = () => {
  query.value = {
    pageNum: 1,
    pageSize: 10,
    total: 0,
    orderByColumn: "create_time",
    goodsName: "",
    isAsc: "desc",
  };
  getList();
};
</script>

<style lang="scss" scoped></style>
