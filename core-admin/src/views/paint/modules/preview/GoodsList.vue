<template>
  <div class="goods-list">
    <div class="py-2 border-bottom sticky-top flex justify-between px-4">
      <div class="flex items-center">
        <span>{{ t["商品列表"] }} [{{ goods.total }}]</span>
      </div>
    </div>
    <ul>
      <li
        v-for="item in goods.list"
        :key="item"
        :class="{ active: active == item }"
        @click="selectItem(item)"
        class="py-1 px-3"
      >
        {{ item.goodsName }}
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { previewTpl } from "@/api/service/template/template";
import { stageConfig } from "@/data/bus/stage";

import { previewImageSrc } from "./bus";

const t = translate("模板模块");
const goods = ref({
  list: [] as any,
  total: 0
});
onMounted(async () => {
  const res = await listGoods({
    pageSize: 20,
    pageNum: 1
  });

  goods.value.list = res.rows;
  goods.value.total = res.total;
});
const active = ref(-1);
/**
 * 注释: 选择商品触发
 *
 * */
const selectItem = async (item: any) => {
  active.value = item;
  const config = { ...stageConfig.value };
  config.goodsId = item.goodsId;
  previewTpl({
    stage: config,
    templateList: []
  }).then((res) => {
    previewImageSrc.value = res.data;
  });
};
</script>

<style lang="scss" scoped>
.goods-list {
  width: 200px;
  background-color: white;
  overflow-y: auto;

  @apply flex flex-col h-full;
  .active {
    background-color: var(--primary);
    color: white;
  }
}
</style>
