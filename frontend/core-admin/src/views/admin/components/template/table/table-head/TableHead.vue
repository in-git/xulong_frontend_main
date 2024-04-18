<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> 表头 </template>

      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
      >
        <a-row :gutter="12">
          <a-col :span="6">
            <a-form-item label="Value 1" label-col-flex="80px">
              <a-input
                v-model="query.value"
                allow-clear
                placeholder="please enter..."
                @keydown.enter="list"
              />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="Value 3" label-col-flex="80px">
              <a-input v-model="query.value" allow-clear placeholder="please enter..." />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button @click="list">刷新</a-button>
              <a-button type="primary" @click="list">查询</a-button>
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
import { create, list } from "../../data/curd";
import { query } from "../../data/table";
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
