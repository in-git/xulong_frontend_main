<template>
  <div class="table-container">
    <a-card :bordered="false" :body-style="{ padding: '0' }">
      <div class="flex justify-between">
        <div class="flex gc-4 align-center">
          <a-button type="primary" @click="create">
            {{ tc["新增"] }}
          </a-button>

          <a-button @click="showColumnConfig = true">
            {{ tc["列配置"] }}
          </a-button>
        </div>

        <div class="flex align-center gc-4">
          <BatchUpgrade v-bind="createConfig" />
          <BatchUpgrade v-bind="updateConfig" />
          <a-button type="outline" @click="manifestFile">
            {{ t["导出商品清单"] }} <IconExport />
          </a-button>
        </div>
      </div>
    </a-card>
    <a-row class="my-12" :gutter="12" justify="space-between">
      <a-col :span="12">
        <div class="flex align-center gc-12">
          <a-input-search
            v-model="query.keyword"
            :placeholder="`${t['商品名称']},${t['条形码']},${t['部门']}`"
            search-button
            allow-clear
            @search="search"
          ></a-input-search>

          <div class="flex text-nowrap align-center gc-12">
            分类
            <a-select
              v-model="query.category"
              style="width: 120px"
              allow-clear
              :options="categoryList"
              @change="search"
            >
            </a-select>
          </div>
          <div style="width: 320px">
            <a-select v-model="query.scope" allow-clear :options="scopeOptions" @change="getList">
            </a-select>
          </div>
        </div>
      </a-col>

      <a-col :span="12">
        <div class="flex justify-right">
          <a-dropdown>
            <a-button>{{ t["共享"] }} <IconDown /></a-button>
            <template #content>
              <a-doption v-for="(item, key) in shareOptions" :key="key" @click="item.action">
                {{ item.title }}
              </a-doption>
            </template>
          </a-dropdown>
          <InDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
        </div>
      </a-col>
    </a-row>

    <a-card :bordered="false">
      <a-table
        v-bind="comTableConfig"
        v-model:selectedKeys="selectedKeys"
        :columns="columnsData"
        :loading="table.loading"
        :page-position="comTableConfig.pagePosition"
        :bordered="{
          bodyCell: comTableConfig.bordered.bodyCell,
          wrapper: comTableConfig.bordered.wrapper,
          headerCell: comTableConfig.bordered.headerCell,
          cell: comTableConfig.bordered.cell
        }"
        :data="table.data"
        :row-selection="{
          showCheckedAll: true,
          type: 'checkbox',
          onlyCurrent: false
        }"
        row-key="goodsId"
        :pagination="{
          pageSize: query.pageSize,
          total: query.total,
          current: query.pageNum,
          showJumper: comTableConfig.pagination.showJumper,
          showPageSize: comTableConfig.pagination.showPageSize,
          showTotal: comTableConfig.pagination.showTotal,
          simple: comTableConfig.pagination.simple,
          showMore: comTableConfig.pagination.showMore
        }"
        @row-dblclick="editItem"
        @page-change="pageChange"
        @page-size-change="pageSizeChange"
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
          <div>
            <a-link @click="editItem(record)">
              {{ tc["编辑"] }}
            </a-link>

            <InDelete :disabled="record.disable" @ok="delByIds(record.goodsId)">
              {{ tc["删除"] }}
            </InDelete>
          </div>
        </template>

        <template #share="{ record }">
          <template v-if="Number(record.share) === 0">
            <icon-stop style="color: red" />
          </template>

          <template v-else>
            <IconCheck style="color: green" />
          </template>
        </template>
      </a-table>
    </a-card>
    <a-modal
      v-model:visible="showGoods"
      :draggable="true"
      :title="tc['操作']"
      :mask-closable="false"
      width="740px"
      :footer="!form.disable"
      :body-style="{ height: '600px' }"
    >
      <a-tabs default-active-key="1" size="medium">
        <a-tab-pane key="1" :title="t['基础字段']">
          <static-form :get-list="getList" />
        </a-tab-pane>
        <a-tab-pane key="2" :title="t['拓展字段']">
          <extends-form />
        </a-tab-pane>
      </a-tabs>
      <template v-if="!form.disable" #footer>
        <a-button type="primary" @click="submit">{{ tc["保存"] }}</a-button>
      </template>
    </a-modal>

    <ColumnConfig v-model:show="showColumnConfig"></ColumnConfig>
  </div>
</template>

<script setup lang="ts">
import { manifestFile } from "@/api/service/goods/goods";
import { scopeOptions } from "@/data/system/selection";
import translate from "@/hook/useTranslate";
import { getGoodsTableConfig } from "@/store/modules/form/form.utils";
import { useEventBus } from "@vueuse/core";
import { computed, onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import ColumnConfig from "./column-config/ColumnConfig.vue";
import columns from "./data/columns";
import { shareOptions } from "./data/options";
import BatchUpgrade from "../../components/BatchUpgrade.vue";
import GlobalSearch from "../../components/GlobalSearch.vue";
import ExtendsForm from "./extends-form/extends-form.vue";
import { form, showGoods } from "./data/form";
import StaticForm from "./static-form/static-form.vue";
import {
  createConfig,
  updateConfig,
  query,
  queryObject,
  selectedKeys,
  table,
  categoryList
} from "./data/table";
import {
  getList,
  pageChange,
  delByIds,
  editItem,
  search,
  create,
  getCateGoryList
} from "./data/curd";

const bus = useEventBus<string>("submit");
const t = translate("商品信息");
const tc = translate("公共模块");

const showColumnConfig = ref(false);

onMounted(async () => {
  getCateGoryList();
  await getList();
});

const submit = () => {
  bus.emit("submit");
};

bus.on((_, category: string) => {
  query.value.category = category;
  getList();
});

const comTableConfig = computed(() => {
  return getGoodsTableConfig().tableConfig;
});
const columnsData = computed(() => {
  function toCamelCase(str: string): string {
    return str.replace(/[-_](\w)/g, (_, c) => c.toUpperCase());
  }
  const result = columns.value.filter((item) => {
    item.title = t.value[item.title as string] || item.title;
    item.align = "center";
    item.slotName = toCamelCase(item.dataIndex || "");
    item.dataIndex = toCamelCase(item.dataIndex || "");

    if (!item.width) item.width = 200;
    const tableConfig = getGoodsTableConfig();

    return (
      Object.values(tableConfig.defaultField).findIndex((e) => {
        return e === item.dataIndex;
      }) > -1
    );
  });
  return result;
});

const pageSizeChange = (size: number) => {
  query.value.pageSize = size;
  getList();
};

const resetQuery = () => {
  query.value = {
    ...queryObject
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
.tags {
  display: grid;
  gap: 8px;
  grid-template-columns: repeat(auto-fit, 40px);
}
</style>
./data/columns ./data/form
