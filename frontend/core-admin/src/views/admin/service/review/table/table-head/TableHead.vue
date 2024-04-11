<template>
  <div class="table-head">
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
          <!-- <a-col :span="6">
            <a-form-item field="type" label="素材尺寸" label-col-flex="80px">
              <a-select v-model="reviewQuery.sizeId" allow-clear :options="typeOptions" />
            </a-form-item>
          </a-col> -->
          <a-col :span="6">
            <a-button type="primary" class="ml-12" @click="getLibraryList">查询</a-button>
          </a-col>
        </a-row>
      </a-form>

      <div class="mb-24">
        <a-row justify="space-between">
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button @click="getLibraryList">刷新</a-button>
            </div>
          </a-col>
          <a-col :span="6">
            <div class="text-right">
              <a-button type="outline" @click="allow()">批量通过</a-button>
            </div>
          </a-col>
        </a-row>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { typeOptions } from "../../../library/data/options";
import { allow, getLibraryList } from "../../data/curd";
import { reviewQuery } from "../../data/data";
</script>

<style lang="scss" scoped>
.table-head {
  ::v-deep(.arco-card-header) {
    border: none;
  }
}
</style>
