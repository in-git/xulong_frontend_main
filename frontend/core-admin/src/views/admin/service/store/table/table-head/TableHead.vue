<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> 门店管理 </template>

      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
      >
        <a-row :gutter="12">
          <a-col :span="6">
            <a-form-item label="门店名称" label-col-flex="80px">
              <a-input v-model="query.storeName" allow-clear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="用户名" label-col-flex="80px">
              <a-input v-model="query.userName" allow-clear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="list">查询</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>

      <div>
        <div class="flex gc-12">
          <a-button type="primary" @click="showForm = true">
            新建
            <template #icon>
              <IconPlus />
            </template>
          </a-button>
          <a-button @click="list">刷新</a-button>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { list } from "../../data/curd";
import { showForm } from "../../data/form";
import { query } from "../../data/table";
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
