<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> LCD设备 </template>

      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
        auto-label-width
      >
        <a-row :gutter="12">
          <a-col :span="6">
            <a-form-item field="value1" label="Value 1">
              <a-input v-model="query.keyword" placeholder="" />
            </a-form-item>
          </a-col>

          <a-col :span="6">
            <div class="flex gc-12">
              <a-button>刷新</a-button>
              <a-button type="primary">查询</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>

      <div>
        <div class="flex gc-12">
          <a-button type="primary" @click="create">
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
import { create, list } from "../data/curd";
import { query } from "../data/table";
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
