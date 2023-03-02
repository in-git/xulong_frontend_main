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
        <x-icon name="arrow-left-right" pointer bg v-tooltip.left="'随机选一个'"></x-icon>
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
        <!-- {{ item.goodsName }} -->
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods";
import { onMounted, ref } from "vue";
var goods = ref({
  list: [] as any,
  total: 0,
});
onMounted(() => {
  listGoods({
    pageSize: 20,
  }).then((res) => {
    console.log(res);

    goods.value.list = res.rows;
    goods.value.total = res.total;
  });
});
const active = ref(-1);
/**
 * todo: 选择商品触发
 *
 * */
const selectItem = (item: any) => {
  active.value = item;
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
