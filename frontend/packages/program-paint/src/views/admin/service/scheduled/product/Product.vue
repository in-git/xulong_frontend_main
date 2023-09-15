<template>
  <div>
    <div class="text-16 px-12 pt-24 flex justify-between align-center">
      <span>{{ t["选择商品"] }}</span>
      <a-input-search
        style="width: 200px"
        size="mini"
        v-model="goodsQuery.goodsName"
        @search="search"
        @keydown.enter="search"
      ></a-input-search>
    </div>
    <a-divider class="my-8" />
    <a-card :bordered="false">
      <a-table
        v-model:selected-keys="selectedKeys"
        :row-selection="{
          type: 'checkbox',
          showCheckedAll: true,
          onlyCurrent: false,
        }"
        size="small"
        :columns="goodColumns"
        :data="goodsList"
        row-key="goodsId"
        @page-size-change="pageChange"
        @page-change="pageChange"
        :pagination="{
          total: goodsQuery.total,
          current: goodsQuery.pageNum,
          pageSize: goodsQuery.pageSize,
        }"
      >
        <template #actions>
          <a-button size="mini" shape="circle">
            <IconCheck />
          </a-button>
        </template>
      </a-table>
    </a-card>

    <div class="flex justify-between mt-12">
      <a-button status="danger" @click="setStep(1)">上一步</a-button>
      <a-button type="primary" @click="nexStep">下一步</a-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import translate from "@/hook/useTranslate";
import { onMounted, ref, watch } from "vue";
import { goodColumns } from "../columns";
import { form, goodsList, selectedKeys, statistics } from "../index";
import { setStep } from "../step";
import { templateQuery } from "@/api/service/template/template";
import { statisticsList, templateList } from "../template/data";

const t = translate("定时任务");

const goodsQuery = ref({
  total: 0,
  pageNum: 1,
  pageSize: 15,
  goodsName: "",
  queryType: 0,
});

const getTemplateList = async () => {
  templateList.value = [];
  const result = await templateQuery(0);
  templateList.value = result.data;

  result.data.forEach((e) => {
    if (e.options) {
      statisticsList.value.push({
        desc: e.desc,
        resolutionId: e.resolutionId,
        count: 0,
      });
    }
  });
};
onMounted(() => {
  getTemplateList();
});
/* to next step */
const nexStep = () => {
  console.log("run");

  goodsList.value.forEach((e) => {
    if (!e.tagCount) return;
    if (selectedKeys.value.includes(e.goodsId)) {
      e.tagCount.forEach((m) => {
        statisticsList.value.forEach((v) => {
          if (v.resolutionId === m.resolutionId) {
            v.count += m.count;
          }
        });
      });
    }
  });
  setStep(3);
  // statistics
};
const getGoods = () => {
  listGoods(goodsQuery.value).then((res) => {
    goodsList.value = res.rows;
    goodsQuery.value.total = res.total;
  });
};
const pageChange = (index: number) => {
  goodsQuery.value.pageNum = index;
  getGoods();
};
onMounted(() => {
  getGoods();
});
watch(form, () => {
  goodsQuery.value = {
    total: 0,
    pageNum: 1,
    pageSize: 17,
    goodsName: "",
    queryType: 0,
  };
  getGoods();
});

const search = () => {
  goodsQuery.value.pageNum = 1;
  getGoods();
};
</script>

<style lang="scss" scoped></style>
