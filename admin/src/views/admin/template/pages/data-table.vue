<template>
  <div>
    <a-card title="标题">
      <a-form :label-col="{ span: 2 }" label-align="left">
        <a-form-item label="搜索">
          <div class="flex gap-4">
            <div>
              <a-input placeholder="请输入"></a-input>
            </div>
            <a-button @click="list">搜索</a-button>
          </div>
        </a-form-item>
        <a-form-item label="选择范围">
          <a-radio-group></a-radio-group>
        </a-form-item>
      </a-form>
      <div class="flex justify-between">
        <div class="flex gap-4">
          <a-button type="primary" @click="create">新建</a-button>
          <a-button @click="list" :loading="table.loading">刷新</a-button>
        </div>
        <div class="flex gap-4">
          <a-button danger type="link">
            批量删除
          </a-button>
          <TableFilter :raw="menuColumns" :columns="menuColumnsRef" :module-name="table.moduleName" />
        </div>
      </div>
    </a-card>

    <XTable :data-source="table.data" :rowKey="table.rowKey" :loading="table.loading" v-model:keys="table.keys"
      :columns="menuColumns" class="mt-4">
    </XTable>
  </div>
</template>

<script setup lang="ts">
import { menuColumns, menuColumnsRef } from "../data/columns"
import { create, list } from "../data/curd"
import { query, table } from "../data/data"


</script>

<style lang="scss" scoped></style>
