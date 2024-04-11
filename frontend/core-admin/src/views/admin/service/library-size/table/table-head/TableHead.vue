<template>
  <div class="table-head">
    <div class="container flex-1">
      <a-form
        :model="sizeQuery"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
      >
        <a-row :gutter="12" class="border-bottom">
          <a-col :span="6">
            <a-form-item field="width" label="宽度" label-col-flex="80px">
              <a-input-number v-model="sizeQuery.width" allow-clear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item field="height" label="高度" label-col-flex="80px">
              <a-input-number v-model="sizeQuery.height" allow-clear />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="sizeList">查询</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>

      <div class="my-24">
        <a-row>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="sizeCreate">
                新建
                <template #icon>
                  <IconPlus />
                </template>
              </a-button>
              <a-button @click="sizeList">刷新</a-button>
            </div>
          </a-col>
        </a-row>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { sizeCreate, sizeList } from "../../data/curd";
import { sizeQuery } from "../../data/table";
</script>

<style lang="scss" scoped>
.table-head {
  ::v-deep(.arco-card-header) {
    border: none;
  }
  ::v-deep(.border-bottom) {
    border-bottom: 1px solid #ddd;
  }
}
</style>
