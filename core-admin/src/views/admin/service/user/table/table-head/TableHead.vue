<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> {{ t["用户管理"] }} </template>

      <a-form
        :model="userQuery"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
        auto-label-width
      >
        <a-row :gutter="12">
          <a-col :span="6">
            <a-form-item field="userName" :label="t['账号']">
              <a-input v-model="userQuery.userName" allow-clear @keydown.enter="search" />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="search"> {{ tc["查询"] }}</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>

      <div>
        <div class="flex gc-12">
          <a-button type="primary" @click="create">
            {{ tc["新建"] }}
            <template #icon>
              <IconPlus />
            </template>
          </a-button>
          <a-button @click="search">{{ tc["刷新"] }}</a-button>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { create, fetchListUser } from "../../data/curd";
import { userQuery } from "../../data/table";

const t = translate("用户管理");
const tc = translate("公共模块");

const search = () => {
  userQuery.value.pageNum = 1;
  fetchListUser();
};
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
