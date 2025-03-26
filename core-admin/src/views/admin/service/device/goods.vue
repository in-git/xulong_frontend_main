<template>
  <div class="goods-list p-2">
    <div>
      <div class="flex gap-2 items-center mb-3">
        <span>{{ t["选择屏幕"] }}</span>
        <a-button
          v-for="(item, key) in dispatchParams.goodsList"
          :key="key"
          :value="item.label"
          :type="dispatchParams.currentScreen === item.label ? 'primary' : 'secondary'"
          @click="selectScreen(item)"
        >
          <span class="label"> {{ item.label }} </span>
        </a-button>
      </div>
      <ProductSelector
        @cellClick="selectGoods"
        :disabled="!dispatchParams.templateId"
        v-model:keys="dispatchParams.selectedGoods"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { Goods } from "@/api/service/goods/types";

import { dispatchParams } from "./form";

const t = translate("价签管理");

const selectScreen = (item: any) => {
  dispatchParams.value.currentScreen = item.label;
  console.log(item);

  if (item.value) {
    dispatchParams.value.selectedGoods = [item.value];
  } else {
    dispatchParams.value.selectedGoods = [];
  }
};

const selectGoods = async (item: Goods) => {
  dispatchParams.value.goodsList.forEach((v) => {
    if (v.label === dispatchParams.value.currentScreen) {
      if (dispatchParams.value.currentScreen === v.label) {
        v.value = item.goodsId;
      }
    }
  });
  // dispatchParams.value.selectedGoods = [];
  // if (goodsList.value.length === 0 || !goodsList.value) {
  //   goodsList.value = [
  //     {
  //       label: "a",
  //       value: ""
  //     }
  //   ];
  // }
  // goodsList.value = (goodsList.value || []).map((e) => {
  //   if (e.label === currentScreen.value) {
  //     e.value = item.goodsId;
  //   }
  //   return e;
  // });
  // form.value.goodsList = dispatchParams.value.goodsList;
  // dispatchParams.value.selectedGoods.push(item.goodsId);
};

// const getList = async () => {
//   loading.value = true;
//   const { rows, total } = await listGoods(query.value);
//   goodsData.value = rows;
//   query.value.total = total;
//   loading.value = false;
// };

// onMounted(async () => {
//   await getList();
// });

// const search = () => {
//   query.value.pageNum = 1;
//   getList();
// };

// watch(showDispatch, () => {
//   query.value.goodsName = "";
//   getList();
//   dispatchParams.value.goodsList = form.value.goodsList!;
//   currentScreen.value = "a";
// });
</script>

<style lang="scss" scoped>
.goods-list {
  width: 400px;
  height: 100%;
  overflow: hidden;
  overflow-y: auto;
}

.label {
  text-transform: uppercase;
}
</style>
