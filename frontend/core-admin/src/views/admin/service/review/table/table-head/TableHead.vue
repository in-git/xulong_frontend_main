<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> 素材审核 </template>
      <div class="container flex-1">
        <a-form
          :model="reviewQuery"
          :wrapper-col-props="{ span: 4 }"
          :label-col-props="{ span: 2 }"
          label-align="left"
        >
          <a-row :gutter="12">
            <a-col :span="6">
              <a-form-item field="name" label="素材名称" label-col-flex="80px">
                <a-input v-model="reviewQuery.name" allow-clear />
              </a-form-item>
            </a-col>
            <a-col :span="6">
              <a-form-item field="type" label="素材类型" label-col-flex="80px">
                <a-select v-model="reviewQuery.type" allow-clear :options="typeOptions" />
              </a-form-item>
            </a-col>
            <a-col :span="6">
              <a-form-item field="type" label="审核状态" label-col-flex="80px">
                <a-select
                  v-model="reviewQuery.status"
                  allow-clear
                  :options="reviewOptions"
                  @change="getLibraryList"
                />
              </a-form-item>
            </a-col>
            <a-col :span="6" class="text-right">
              <a-button type="primary" class="ml-12" @click="getLibraryList">查询</a-button>
            </a-col>
          </a-row>
        </a-form>

        <div class="flex gc-12">
          <div class="flex gc-12">
            <a-button @click="getLibraryList">刷新</a-button>
          </div>
          <div class="text-right">
            <a-button type="outline" @click="allow()">批量通过</a-button>
          </div>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { typeOptions } from "../../../library/data/options";
import { allow, getLibraryList } from "../../data/curd";
import { reviewQuery } from "../../data/data";
import { reviewOptions } from "../../data/options";
</script>

<style lang="scss" scoped>
.table-head {
  ::v-deep(.arco-card-header) {
    border: none;
  }
}
</style>
