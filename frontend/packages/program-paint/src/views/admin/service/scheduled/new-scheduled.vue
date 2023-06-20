<template>
  <div class="px-16 flex gr-8 w-100">
    <a-card class="flex-1" :bordered="false">
      <div class="flex flex-col gr-8">
        <h1 class="title">定时/修改计划</h1>
        <div>定时计划名称:<a-input style="width: 400px" /></div>
        <div>定时次数:<a-input style="width: 400px" /></div>
        <div>
          <div>
            <span>定义时间段</span>
            <a-date-picker show-time style="width: 200px" />
            <a-date-picker show-time style="width: 200px" />
          </div>
        </div>
        <div class="week">
          <div v-for="item in weeks">
            {{ item.label }}
          </div>
        </div>
        <div class="flex gc-12">
          <span>变价百分率</span>
          <div class="flex flex-col gr-4">
            <div class="text-nowrap flex align-center">
              <div class="change-title">零售价</div>
              <span> <a-input />% </span>
            </div>
            <div class="text-nowrap flex align-center">
              <div class="change-title">会员价</div>
              <span> <a-input />% </span>
            </div>
            <div class="text-nowrap flex align-center">
              <div class="change-title">促销价</div>
              <span> <a-input />% </span>
            </div>
          </div>
        </div>
      </div>
    </a-card>

    <a-card title="商品" class=" flex-1 mt-12">
      <div class="flex gc-8">
        <a-card title="待选择商品" class="flex-1"  :bordered="false">
          <a-table :data="goodsData" :columns="goodColumns"></a-table>
        </a-card>
        <a-card title="任务商品" class="flex-1"  :bordered="false">
          <a-table :data="scheduledData" :columns="goodColumns"></a-table>
        </a-card>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import { ref } from "vue";
import { weeks } from ".";
const goodsData = ref<Goods[]>([]);
const scheduledData = ref([]);
const goodColumns = [
  { title: "商品名称", dataIndex: "goodsName", slotName: "goodsName" },
];
listGoods().then((res) => {
  goodsData.value = res.rows;
});
</script>

<style lang="scss" scoped>
.title {
  width: fit-content;
}
.week {
  display: flex;
  gap: 8px;
  div {
    width: fit-content;
    padding: 8px 12px;
    background-color: red;
    color: white;
  }
}
.change-title {
  background-color: red;
  color: white;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 40px;
}
</style>
