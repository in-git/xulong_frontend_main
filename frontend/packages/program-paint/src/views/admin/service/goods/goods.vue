<template>
  <div class="p-16">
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
          编辑
        </a-button>

        <a-divider :direction="'vertical'" />

        <GlobalUpload
          :download-array="downloadArray"
          :upload-array="uploadArray"
          url="/goods/goods/xlsx"
        />

        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
      <div class="flex align-center gc-4">
        <a-popover
          trigger="click"
          position="bottom"
          :arrow-style="{ display: 'none' }"
          content-class="p-8"
        >
          <a-button size="mini">表配置</a-button>
          <template #content>
            <GlobleTableConfig
              :table-config="getGoodsTableConfig().tableConfig"
            ></GlobleTableConfig>
          </template>
        </a-popover>

        <a-popover trigger="click" position="bottom">
          <a-button size="mini">列配置</a-button>
          <template #content>
            <a-transfer
              @change="setColumns"
              :data="transferColumns()"
              v-model:model-value="getGoodsTableConfig().defaultField"
              :title="['已隐藏', '已显示']"
            />
          </template>
        </a-popover>

        <a-input-search
          size="mini"
          search-button
          v-model="query.goodsName"
          @search="search"
          @keydown.enter="search"
          :button-text="tc['搜索']"
        />

        <a-button size="mini" status="danger" @click="refresh">
          {{ tc["重置"] }}
        </a-button>
      </div>
    </div>

    <a-divider></a-divider>

    <a-table
      :scroll="{ x: '100%', y: '720px' }"
      :columns="columnsData"
      v-bind="comTableConfig"
      :page-position="comTableConfig.pagePosition"
      :bordered="{
        bodyCell: comTableConfig.bordered.bodyCell,
        wrapper: comTableConfig.bordered.wrapper,
        headerCell: comTableConfig.bordered.headerCell,
        cell: comTableConfig.bordered.cell,
      }"
      class="my-table"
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
        showJumper: true,
        showPageSize: true,
        showTotal: true,
      }"
    >
      <template #empty>
        <a-empty> MAYBE NULL </a-empty>
      </template>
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
      width="700px"
      :body-style="{ height: '600px' }"
    >
      <a-tabs default-active-key="1" size="mini">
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
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { computed, nextTick, onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import columns, { transferColumns } from "./columns";
import { Message } from "@arco-design/web-vue";
import {
  delGoods,
  findGoodsExpandFields,
  getGoods,
  listGoods,
} from "@/api/service/goods/goods";

import GlobleTableConfig from "@/views/admin/components/GlobleTableConfig.vue";
import { Goods } from "@/api/service/goods/types";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import StaticForm from "./static-form.vue";
import ExtendsForm from "./extends-form.vue";
import { form, fileList } from "./form";
import { resetForm } from "@/utils/form";
import GlobalUpload from "../../components/GlobalUpload.vue";
import { useEventBus } from "@vueuse/core";
import { getGoodsTableConfig } from "@/store/modules/form/form.utils";
import { getColumns } from "../../utils/form";
const bus = useEventBus<string>("submit");

// const initFilter = ["optional", "index", "goodsName", "storeName", "barCode"];
// const filter = ref(initFilter);

const t = translate("商品信息");
const tc = translate("公共模块");
const { selectedKeys } = useTableConfig([]);
const tableData = ref([] as Array<Goods>);
const query = ref({
  pageNum: 1,
  pageSize: 20,
  total: 0,
  orderByColumn: "goods_id",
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
async function delByIds(id?: any) {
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
}

/**
 * todo: 编辑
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
    modal: true,
  };
  fileList.value.push(form.value.goodsPhoto);
};
/**
 * todo: 保存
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
const setColumns = () => {
  const config = getGoodsTableConfig();
  console.log(config.defaultField.length);

  if (config.defaultField.length === 0) {
    config.defaultField = [
      "optional",
      "index",
      "goodsName",
      "storeName",
      "barCode",
    ];
  }
};
const filed = computed(() => {
  return getGoodsTableConfig();
});
const comTableConfig = computed(() => {
  return getGoodsTableConfig().tableConfig;
});
const columnsData = computed(() => {
  return getColumns(columns).filter((item) => {
    item.title = t.value[item.title as string];
    item.align = "center";
    item.slotName = item.dataIndex;
    if (!item.width) item.width = 200;
    return (
      Object.values(filed.value.defaultField).findIndex(
        (e) => e === item.dataIndex
      ) > -1
    );
  });
});
const refresh = () => {
  query.value = {
    pageNum: 1,
    pageSize: 10,
    total: 0,
    orderByColumn: "goods_id",
    goodsName: "",
    isAsc: "desc",
  };
  getList();
};
const search = () => {
  query.value.pageNum = 1;
  getList();
};
const pageSizeChange = (size: number) => {
  query.value.pageSize = size;
  getList();
};
</script>
