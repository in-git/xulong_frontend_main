<template>
  <div class="table-head">
    <div class="container flex-1">
      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
      >
        <a-row :gutter="12" class="border-bottom">
          <a-col :span="6">
            <a-form-item field="value1" label="商品名" label-col-flex="80px">
              <a-input
                v-model="goodsQuery.goodsName"
                allow-clear
                placeholder="请输入商品名"
                @change="loadGoods"
              />
            </a-form-item>
          </a-col>

          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="loadGoods">查询</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>

      <div class="my-24">
        <a-row>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="loadGoods">刷新</a-button>
            </div>
          </a-col>
        </a-row>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { goodsQuery, loadGoods } from "../../data/data";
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
