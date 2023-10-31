<template>
  <div class="table-container">
    <div class="flex justify-between">
      <div class="flex gc-4 align-center">
        <a-button size="mini" type="primary" @click="newAddly">
          {{ tc["新增"] }}
        </a-button>

        <a-button
          size="mini"
          :disabled="selectedKeys.length !== 1"
          @click="editItem()"
        >
          {{ tc["编辑"] }}
        </a-button>

        <a-popover
          trigger="click"
          position="bottom"
          :arrow-style="{ display: 'none' }"
          content-class="p-8"
        >
          <a-button size="mini">{{ t["表配置"] }}</a-button>
          <template #content>
            <GlobleTableConfig
              :table-config="getGoodsTableConfig().tableConfig"
            ></GlobleTableConfig>
          </template>
        </a-popover>

        <a-button size="mini" @click="showColumnConfig = true">{{
          t["列配置"]
        }}</a-button>
        <div class="relative">
          <a-dropdown-button size="mini" @click="showCategory = true">
            <div class="text-12">{{ t["分类"] }}</div>

            <template #icon>
              <icon-down />
            </template>
            <template #content>
              <div style="width: 120px">
                <a-doption
                  v-for="item in categoryList"
                  :key="item.categoryId"
                  @click="selectByCategory(item.categoryName)"
                >
                  {{ item.categoryName }}
                </a-doption>
                <a-button
                  size="mini"
                  class="w-100"
                  status="danger"
                  @click="resetQuery"
                >
                  {{ t["清空"] }}
                </a-button>
              </div>
            </template>
          </a-dropdown-button>

          <Category></Category>
        </div>
      </div>

      <div class="flex align-center gc-4">
        <GlobalUpload
          :download-array="downloadArray"
          :upload-array="uploadArray"
          url="/goods/goods/xlsx"
        />

        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
    </div>
    <GlobalSearch
      v-model:keyword="query.keyword"
      @search="search"
      class="py-24"
      @reset="resetQuery"
      :placeholder="`${t['商品名称']},${t['条形码']},${t['部门']}`"
    />

    <a-table
      :scroll="{ x: '100%', y: `${comTableConfig.height}px` }"
      :columns="columnsData"
      v-bind="comTableConfig"
      :loading="tableLoading"
      :page-position="comTableConfig.pagePosition"
      :bordered="{
        bodyCell: comTableConfig.bordered.bodyCell,
        wrapper: comTableConfig.bordered.wrapper,
        headerCell: comTableConfig.bordered.headerCell,
        cell: comTableConfig.bordered.cell,
      }"
      @row-dblclick="rowDblClick"
      :data="tableData"
      :row-selection="{
        showCheckedAll: true,
        type: 'checkbox',
        onlyCurrent: false,
      }"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      @page-size-change="pageSizeChange"
      row-key="goodsId"
      :pagination="{
        pageSize: query.pageSize,
        total: query.total,
        current: query.pageNum,
        showJumper: comTableConfig.pagination.showJumper,
        showPageSize: comTableConfig.pagination.showPageSize,
        showTotal: comTableConfig.pagination.showTotal,
        simple: comTableConfig.pagination.simple,
        showMore: comTableConfig.pagination.showMore,
      }"
    >
      <template #index="{ rowIndex }">{{ rowIndex + 1 }}</template>
      <template #goodsPhoto="{ record }">
        <div style="height: 60px">
          <a-image
            v-if="!!record.goodsPhoto"
            :src="record.goodsPhoto"
            :preview="false"
            fit="contain"
            height="60"
          ></a-image>
        </div>
      </template>
      <template #optional="{ record }">
        <div class="flex gc-4 justify-center">
          <a-button size="mini" @click="editItem(record)">
            {{ tc["编辑"] }}
          </a-button>

          <InDelete @ok="delByIds(record.goodsId)" size="mini">
            {{ tc["删除"] }}
          </InDelete>
        </div>
      </template>
    </a-table>
    <a-modal
      v-model:visible="form.modal"
      :draggable="true"
      :title="tc['操作']"
      :mask-closable="false"
      width="740px"
      :body-style="{ height: '600px' }"
    >
      <a-tabs default-active-key="1" size="medium">
        <a-tab-pane key="1" :title="t['基础字段']">
          <static-form :getList="getList" />
        </a-tab-pane>
        <a-tab-pane key="2" :title="t['拓展字段']">
          <extends-form />
        </a-tab-pane>
      </a-tabs>
      <template #footer>
        <a-button @click="submit">{{ t["保存"] }}</a-button>
      </template>
    </a-modal>

    <ColumnConfig v-model:show="showColumnConfig"></ColumnConfig>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { computed, onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import ColumnConfig from "./column-config/ColumnConfig.vue";
import columns, { fixedFields, transferColumns } from "./columns";
import { Message } from "@arco-design/web-vue";
import {
  delGoods,
  findGoodsExpandFields,
  getGoods,
  listGoods,
} from "@/api/service/goods/goods";

import GlobleTableConfig from "@/views/admin/components/GlobleTableConfig.vue";
import { Goods } from "@/api/service/goods/types";
import translate from "@/hook/useTranslate";
import StaticForm from "./static-form/static-form.vue";
import ExtendsForm from "./extends-form/extends-form.vue";
import { form, fileList, customFieldList } from "./form";
import { resetForm } from "@/utils/form";
import GlobalUpload from "../../components/GlobalUpload.vue";
import { useEventBus } from "@vueuse/core";
import { getGoodsTableConfig } from "@/store/modules/form/form.utils";
import { getColumns } from "../../utils/form";
import GlobalSearch from "../../components/GlobalSearch.vue";
import Category from "./category/category.vue";
import { categoryList, showCategory } from "./category/category";
import { queryField } from "@/api/service/field/field";

const bus = useEventBus<string>("submit");
const t = translate("商品信息");
const tc = translate("公共模块");

const tableLoading = ref(false);
const { selectedKeys } = useTableConfig([]);
const tableData = ref([] as Array<Goods>);
const showColumnConfig = ref(false);
// This corresponds to the search conditions.
const query = ref({
  pageNum: 1,
  pageSize: 20,
  total: 0,
  orderByColumn: "goods_id",
  isAsc: "desc",
  /* Query bar code conditions */
  barCode: "",
  /* Search the condition of the product name */
  keyword: "",
  // If you need to go through another query, just create a new field here
  // These fields must come from the "./columns" file
  /* Exmaple: */
  retailPrice: "",
  category: "",
});

async function getList() {
  tableLoading.value = true;
  form.value.expands = [];
  const res = await listGoods({
    ...query.value,
  });
  tableData.value = res.rows;
  query.value.total = res.total;
  tableLoading.value = false;

  const { data: fields } = await queryField();

  tableData.value = tableData.value.map((e) => {
    if (e.expands) {
      e.expands.forEach((v) => {
        const target = fields.find((m: any) => {
          if (m.fieldId === v.fieldId) {
            return m;
          }
        });
        if (!target) return;
        //    @ts-ignore
        e[target.fieldCode] = v.value;
      });
    }
    return e;
  });
}

const downloadArray = [
  {
    text: t.value["商品新增模版"],
    type: 0,
  },
  {
    text: t.value["商品改价模板"],
    type: 1,
  },
];

const uploadArray = [
  {
    text: t.value["商品批量新增"],
    type: 0,
  },
  {
    text: t.value["商品批量改价"],
    type: 1,
  },
];

onMounted(async () => {
  await getList();
});
function pageChange(index: number) {
  query.value.pageNum = index;
  getList();
}

const newAddly = () => {
  resetForm(form.value);
  form.value.modal = true;
};
const delByIds = async (id?: any) => {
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
  selectedKeys.value = [];
};

/**
 * 注释: 编辑
 *
 * */
const editItem = async (item?: any) => {
  let config = "";
  if (!item) {
    config = selectedKeys.value[0];
  } else {
    config = item.goodsId;
  }
  form.value.modal = true;
  const res = await getGoods(config);
  form.value = {
    ...res.data,
    barCode: parseInt(res.data.barCode),
    modal: true,
  };
  fileList.value.push(form.value.goodsPhoto);
};
/**
 * 注释: 保存
 *
 * */
const submit = () => {
  bus.emit("submit");
  // if (form.value.goodsId) {
  //   const res = await updateGoods(form.value);
  //   getResult(res, getList, form.value);
  // } else {
  //   const res = await addGoods(form.value);
  //   getResult(res, getList, form.value);
  // }
};

bus.on((_, category: string) => {
  query.value.category = category;
  getList();
});
/**
 * 注释: 双击行编辑
 *
 * */
const rowDblClick = (record: Goods | any) => {
  editItem(record);
};
const comTableConfig = computed(() => {
  return getGoodsTableConfig().tableConfig;
});
const columnsData = computed(() => {
  let result = columns.value.filter((item) => {
    item.title = t.value[item.title as string] || item.title;
    item.align = "center";
    item.slotName = item.dataIndex;
    if (!item.width) item.width = 200;
    const tableConfig = getGoodsTableConfig();

    return (
      Object.values(tableConfig.defaultField).findIndex((e) => {
        return e === item.dataIndex;
      }) > -1
    );
  });
  console.log(result);

  return result;
});
// const refresh = () => {
//   query.value = {
//     pageNum: 1,
//     pageSize: 10,
//     total: 0,
//     orderByColumn: "goods_id",
//     goodsName: "",
//     isAsc: "desc",
//     barcode: "",
//   };
//   getList();
// };
const search = () => {
  query.value.pageNum = 1;
  getList();
};
const pageSizeChange = (size: number) => {
  query.value.pageSize = size;
  getList();
};
const selectByCategory = (category: string) => {
  query.value.category = category;
  getList();
};
const resetQuery = () => {
  query.value = {
    pageNum: 1,
    pageSize: 20,
    total: 0,
    orderByColumn: "goods_id",
    isAsc: "desc",
    /* Query bar code conditions */
    barCode: "",
    /* barcode ,department,product name */
    keyword: "",
    retailPrice: "",
    category: "",
  };
  getList();
};
</script>
<style scoped lang="scss">
.search-input {
  width: 400px;
  input {
    width: 300px;
    border: 2px solid #111;
    border-radius: 20px;
    text-align: center;
    color: #333;
    line-height: 36px;
  }
  button {
    border: none;
    width: 60px;
  }
}
</style>
