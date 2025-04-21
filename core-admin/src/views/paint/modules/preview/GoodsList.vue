<template>
  <div class="goods-list">
    <div class="py-2 border-bottom sticky-top flex justify-between px-4">
      <div class="flex items-center">
        <span>{{ t["商品列表"] }} [{{ query.total }}]</span>
      </div>
    </div>
    <a-spin dot :loading="goods.loading">
      <ul>
        <li
          v-for="(item, key) in goods.data"
          :key="key"
          :class="{ active: active == item.goodsId }"
          @click="selectItem(item)"
          class="py-1 px-3"
        >
          {{ item.goodsName }}
        </li>
      </ul>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { previewTpl } from "@/api/service/template/template";
import { stageConfig } from "@/data/bus/stage";

import { previewImageSrc } from "./bus";
import { Goods } from "@/api/service/goods/types";

const t = translate("模板模块");
const goods = useTable<Goods>();

const query = useQuery<Goods>({
  pageSize: 20
});
onMounted(async () => {
  goods.value.loading = true;
  const res = await listGoods(query.value);
  goods.value.data = res.rows;
  query.value.total = res.total;
  goods.value.loading = false;
});
const active = ref<string>();
/**
 * 注释: 选择商品触发
 *
 * */
const selectItem = async (item: Goods) => {
  active.value = item.goodsId;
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
