<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> {{ t["下发记录"] }} </template>

      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
        auto-label-width
      >
        <div class="flex">
          <div>
            <a-input
              class="w-[200px]"
              v-model="detailQuery.mediaId"
              @keydown.enter="searchDetail"
            />
          </div>
          <a-button type="primary" @click="searchDetail">{{ tc["查询"] }}</a-button>
          <div class="w-[200px]">
            <a-select
              @change="searchDetail"
              v-model="detailQuery.status"
              :options="translateOptions(triggerOptions, '公共模块')"
            />
          </div>
        </div>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { triggerOptions } from "@/data/system/options";
import { detailQuery, searchDetail } from "./data";
import { translateOptions } from "@/utils/form";

const tc = translate("公共模块");
const t = translate("下发记录");
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
