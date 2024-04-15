<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> 闪灯记录列表 </template>

      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
      >
        <a-row :gutter="12">
          <a-col :span="6">
            <a-form-item label="标签编号" label-col-flex="80px">
              <a-input v-model="query.tagCode" allow-clear placeholder="请输入标签编号." />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item label="站点编号" label-col-flex="80px">
              <a-input v-model="query.stationNum" allow-clear placeholder="请输入站点编号." />
            </a-form-item>
          </a-col>
          <a-col :span="4">
            <a-button @click="list">刷新</a-button>
            <a-button type="primary" @click="list">查询</a-button>
          </a-col>
        </a-row>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { list } from "../../data/curd";
import { query } from "../../data/table";
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
