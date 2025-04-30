<template>
  <div>
    <x-collapse expand :title="t['静态模板']" class="px-4">
      <ul class="component-container">
        <template v-for="item in staticTemplateList" :key="item.title">
          <a-tooltip :content="item.title">
            <li class="component-item" @click="selectNav(item)">
              <component :is="item.icon" :size="20"></component>
              <div>{{ item.title }}</div>
            </li>
          </a-tooltip>
        </template>
      </ul>
    </x-collapse>
    <x-collapse expand :title="t['动态模板']" class="px-4">
      <ul class="component-container">
        <li
          v-for="(item, key) in dynamicImageList"
          :key="key"
          class="component-item"
          @click="item.event"
        >
          <component :is="item.icon" :size="20"></component>
          <div>{{ item.text }}</div>
        </li>
      </ul>
    </x-collapse>
    <x-collapse expand :title="t['动态文本']" class="px-4">
      <ul class="component-container">
        <li
          v-for="(item, key) in filedList"
          :key="key"
          class="component-item"
          @click="createDText(item)"
        >
          {{ item.fieldName }}
        </li>
      </ul>
      <div v-if="query.pageSize !== query.total" class="load-more" @click="loadMore">
        {{ t["加载全部"] }}
      </div>
    </x-collapse>
  </div>
</template>

<script setup lang="ts">
import { findGoodsExpandFields } from "@/api/service/goods/goods";

import { IShapeNavConfigProps, IType } from "@/interface/shape/IShape";
import { createDynamicText } from "@/store/events/shape.create";

import XCollapse from "@/views/paint/components/XCollapse.vue";
import { dynamicImageList, staticTemplateList } from "./fields";
const t = translate("模板模块");
const query = ref({
  total: 0,
  pageSize: 10,
  loadAll: true
});

const filedList = ref([] as Array<any>);

const getList = async () => {
  const fields = await findGoodsExpandFields(true);
  if (fields.code === 200) {
    query.value.total = fields.data.length;
    filedList.value = fields.data;
  }
};
onMounted(async () => {
  getList();
});
/**
 * 注释:加载更多
 *
 * */
const loadMore = () => {
  query.value.pageSize = query.value.total;
  getList();
};
/**
 * 注释: 选择触发
 *
 * */
const selectNav = (item: IShapeNavConfigProps) => {
  // eslint-disable-next-line no-unused-expressions
  item.event && item.event();
  item.showSubItems = !item.showSubItems;
};
/**
 * 注释: 创建动态字段
 *
 * */
const createDText = (item: any) => {
  createDynamicText(`{{${item.fieldName}}}`, item.fieldCode, item.fieldId, item.fieldType);
};
</script>

<style lang="scss" scoped>
// .dynamic-template {
//   width: 100%;
//   color: var(--color-text-1);
//   background: var(--color-bg-3);
//   ul.filed-list {
//     display: grid;
//     grid-template-columns: repeat(auto-fit, minmax(100px, 0.5fr));
//     justify-content: space-between;
//     li {
//       text-align: center;
//       height: 32px;
//       border: 1px solid #eee;
//     }
//   }
//   .item-list {
//     display: grid;
//     grid-template-columns: repeat(auto-fit, minmax(58px, 0.3fr));
//     flex-wrap: wrap;
//     column-gap: 8px;
//     .item-desc {
//       line-height: 16px;
//     }
//   }
// }
.component-item {
  @apply cursor-pointer hover:bg-slate-2  px-2 py-2 text-center rounded-1;
}
.component-container {
  @apply gap-2 grid grid-cols-3;
}
.load-more {
  @apply text-gray-500 text-center cursor-pointer;
}
</style>
