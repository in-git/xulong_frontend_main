<template>
  <div>
    <div>
      <div class="production-item">
        <div>
          {{ tc["搜索"] }}
        </div>
        <div>
          <a-input-search
            v-model="query.keyword"
            :placeholder="`${t['商品名称']},${t['条形码']},${t['部门']}`"
            search-button
            allow-clear
            @search="search"
            @keydown.enter="search"
            class="h-fit w-fit"
          ></a-input-search>
        </div>
      </div>
      <div class="production-item">
        <div>{{ t["分类"] }}</div>
        <a-radio-group
          v-model="query.category"
          allow-clear
          :options="categoryList"
          @change="search"
          v-if="categoryList.length > 0"
        >
        </a-radio-group>
        <span v-else class="text-gray-500">
          {{ tc["空"] }}
        </span>
      </div>
      <div class="production-item">
        <div>{{ tc["范围"] }}</div>
        <Scope type="radio" v-model="query.scope" @change="getList" />
      </div>
      <div class="production-item">
        <div>{{ t["共享"] }}</div>
        <a-button v-for="(item, key) in shareOptions" :key="key" @click="item.action">
          {{ item.title }}
        </a-button>
      </div>

      <div class="production-item">
        <div>{{ tc["操作"] }}</div>
        <div class="flex">
          <BatchUpgrade v-bind="createConfig" />
          <BatchUpgrade v-bind="updateConfig" />
          <a-button type="outline" @click="manifestFile">
            {{ t["导出商品清单"] }} <IconExport />
          </a-button>
        </div>
        <DeleteAll @confirm="confirm" />
      </div>

      <div class="flex gap-2">
        <a-button type="primary" @click="create">
          {{ tc["新增"] }}
        </a-button>
        <a-button @click="getList" ghost> {{ tc["刷新"] }} </a-button>
        <a-button @click="showColumnConfig">
          {{ tc["列配置"] }}
        </a-button>

        <InDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import BatchUpgrade from "@/views/admin/components/BatchUpgrade.vue";
import { shareOptions } from "../data/options";
import { createConfig, updateConfig, query, categoryList, selectedKeys } from "../data/table";
import { getList, search, create, delByIds } from "../data/curd";

const t = translate("商品信息");
const tc = translate("公共模块");
import { manifestFile } from "@/api/service/goods/goods";
import DeleteAll from "./DeleteAll.vue";
import InDelete from "@/views/admin/components/InDelete.vue";
const emit = defineEmits(["column", "confirm"]);

const showColumnConfig = () => {
  emit("column");
};
const confirm = () => {
  emit("confirm");
};
</script>

<style lang="scss" scoped>
.production-item {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 1rem 0;
}
</style>
