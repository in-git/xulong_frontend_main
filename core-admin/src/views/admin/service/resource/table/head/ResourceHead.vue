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
                @change="loadGoods"
              />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item field="value1" :label="t['条形码']">
              <a-input v-model="goodsQuery.barCode" class="w-100" allow-clear @change="loadGoods" />
            </a-form-item>
          </a-col>

          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="loadGoods"> {{ tc["查询"] }}</a-button>
            </div>
          </a-col>
          <a-col :span="6">
            <div class="flex justify-right gc-4">
              <a-button @click="match"> {{ t["自动匹配"] }} </a-button>
              <a-button @click="asyncProduct">{{ t["同步门店商品素材"] }}</a-button>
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
    <a-modal v-model:visible="visible" :footer="false" :title="t['同步门店商品素材']">
      <AsyncStore @close="visible = false" />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { goodsAutoMatch } from "@/api/service/goods/goods";
import translate from "@/hook/useTranslate";
import { resp } from "@/utils/form";
import { useEventBus } from "@vueuse/core";
import { ref } from "vue";
import { goodsQuery, loadGoods } from "../../data/data";
import AsyncStore from "./AsyncStore.vue";

const bus = useEventBus("resourceBus");
const visible = ref(false);
const asyncProduct = async () => {
  visible.value = true;
};

const t = translate("商品信息");
const tc = translate("公共模块");

const match = async () => {
  await resp(goodsAutoMatch);
  bus.emit("match");
};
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
