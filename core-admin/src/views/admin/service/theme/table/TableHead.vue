<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> {{ tc["列表"] }} </template>

      <a-form :model="{}" label-align="left" auto-label-width :wrapper-col-props="{ span: 8 }">
        <a-row>
          <a-col :span="16">
            <a-form-item :label="tc['名称']">
              <a-input
                v-model="query.themeName"
                allow-clear
                @clear="search"
                @keydown.enter="search"
              />
            </a-form-item>
            <a-form-item :label="tc['分类']">
              <div class="flex items-start">
                <a-button @click="getAll" class="mr-4" type="outline"> {{ tc["所有"] }} </a-button>
                <ThemeCategory @change="search" v-model="query.category" />
              </div>
              <!-- <lcd-theme-selector @change="search" v-model="query.category" /> -->
            </a-form-item>
            <a-form-item :label="tc['数据范围']">
              <a-radio-group
                v-model="query.scope"
                :options="options"
                @change="search"
              ></a-radio-group>
            </a-form-item>
            <a-form-item>
              <a-pagination
                v-model="query.pageNum"
                :page-size="query.pageSize"
                :total="query.total!"
                show-total
                show-page-size
                @page-size-change="pageSizeChange"
                @change="onChange"
              ></a-pagination>
            </a-form-item>
            <div class="flex gc-12">
              <div>
                <a-button type="primary" @click="create"> {{ tc["新增"] }}</a-button>
              </div>
              <a-button @click="search"> {{ tc["刷新"] }}</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
import { create, search, list } from "../data/curd";
import { query } from "../data/table";
import ThemeCategory from "./ThemeCategory.vue";

const tc = translate("公共模块");

const options = [
  {
    label: tc.value["公共"],
    value: ENUM_DATA_SCOPE.COMMON
  },
  {
    label: tc.value["本门店"],
    value: ENUM_DATA_SCOPE.SELF
  }
];
const getAll = () => {
  query.value.category = "";
  search();
};
const onChange = (page: number) => {
  query.value.pageNum = page;
  list();
};
const pageSizeChange = (size: number) => {
  query.value.pageSize = size;
  list();
};
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
