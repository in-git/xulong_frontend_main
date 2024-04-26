<template>
  <div class="table-head">
    <div class="container flex-1">
      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
        auto-label-width
      >
        <a-row :gutter="12" class="border-bottom">
          <a-col :span="6">
            <a-form-item field="value1" :label="t['商品名称']">
              <a-input
                v-model="goodsQuery.goodsName"
                class="w-100"
                allow-clear
                :placeholder="t['请输入商品名称']"
                @change="loadGoods"
              />
            </a-form-item>
          </a-col>

          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="loadGoods"> {{ tc["查询"] }}</a-button>
            </div>
          </a-col>
          <a-col :span="12">
            <div class="text-right">
              <a-button @click="asyncProduct">同步</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>

      <div class="my-24">
        <a-row>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="loadGoods">
                {{ tc["刷新"] }}
              </a-button>
            </div>
          </a-col>
        </a-row>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { librarySync } from "@/api/service/library/library";
import translate from "@/hook/useTranslate";
import { resp } from "@/utils/form";
import { goodsQuery, loadGoods } from "../../data/data";

const asyncProduct = async () => {
  resp(librarySync);
};
const t = translate("商品信息");
const tc = translate("公共模块");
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
