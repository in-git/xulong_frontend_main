<template>
  <div class="goods-list">
    <div
      class="py-2 text-666 border-bottom sticky-top header flex justify-between px-2"
    >
      <div class="flex align-center">
        <x-icon name="list"></x-icon>
        <span>商品列表[{{ goods.total }}]</span>
      </div>
      <div>
        <x-icon
          name="arrow-left-right"
          pointer
          v-tooltip.left="'随机'"
        ></x-icon>
      </div>
    </div>
    <ul class="mt-2 list-container px-2">
      <li
        class="px-4 mb-1"
        v-for="item in goods.list"
        :class="{ active: active == item }"
        @click="selectItem(item)"
        :key="item"
      >
        <x-text-image
          :active="active == item"
          :text="item.goodsName"
        ></x-text-image>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods";
import { previewTpl } from "@/api/service/template";
import { shapeList } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import { onMounted, ref } from "vue";
import { previewImageSrc } from "./bus";
var goods = ref({
  list: [] as any,
  total: 0,
});
onMounted(() => {
  listGoods({
    pageSize: 20,
  }).then((res) => {
    goods.value.list = res.rows;
    goods.value.total = res.total;
  });
});
const active = ref(-1);
/**
 * todo: 选择商品触发
 *
 * */
const selectItem = async (item: any) => {
  active.value = item;
  stageConfig.value.goodsId = item.goodsId;
  console.log( stageConfig.value);

  previewTpl({
    stage: stageConfig.value,
    shapeList: shapeList.value,
  }).then((res) => {
    console.log( res.data);
    previewImageSrc.value = res.data;
  });
};
</script>

<style lang="scss" scoped>
.goods-list {
  width: 300px;
  height: calc(100% - 43px);
  background-color: white;
  overflow-y: auto;
  .header {
    background-color: white;
  }
  li {
    line-height: $item-height;
    height: $item-height;
    border-radius: 4px;
    cursor: pointer;
    &:hover {
      background-color: #eee;
    }
  }
  li.active {
    background-color: $primary;
    color: white;
  }
}
</style>
