<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> {{ t["主题分类"] }} </template>

      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
        auto-label-width
      >
        <a-row :gutter="12">
          <a-col :span="6">
            <a-form-item :label="t['分类名称']">
              <a-input
                v-model="query.categoryName"
                allow-clear
                @clear="search"
                @keydown.enter="search"
              />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <div class="flex gap-3">
              <a-button @click="search"> {{ t["刷新"] }}</a-button>
              <a-button type="primary" @click="search"> {{ t["查询"] }}</a-button>
            </div>
          </a-col>
        </a-row>
        <a-form-item>
          <Scope
            v-model="query.scope"
            @click="search"
            :include="['-', '5']"
            class="w-[200px]"
          ></Scope>
        </a-form-item>
      </a-form>

      <div>
        <div class="flex gap-3">
          <a-button type="primary" @click="create">
            {{ t["新建"] }}
            <template #icon>
              <IconPlus />
            </template>
          </a-button>
          <a-button @click="list">{{ t["刷新"] }}</a-button>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { create, list, search } from "../data/curd";
import { query } from "../data/table";

const t = translate("公共模块");
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
