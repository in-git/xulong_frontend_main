<template>
  <div class="goods-list">
    <div class="py-2 text-666 x-header">
      <x-icon name="list"></x-icon>
      <span>商品列表</span>
    </div>
    <ul class="mt-2 list-container px-2">
      <li
        class="px-4 mb-1"
        v-for="item in goodsList"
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
var goodsList = ref();
onMounted(() => {
  listGoods({
    pageSize: 20,
  }).then((res) => {
    console.log(res);
    goodsList.value = res.rows;
  });
});
const active = ref(10);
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
  height: calc(100%);
  background-color: white;
  .list-container {
    overflow-y: auto;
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
