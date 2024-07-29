<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> {{ t["固件升级记录"] }}</template>
      <div>
        <div class="flex gc-12">
          <a-button type="primary" @click="list">
            {{ tc["刷新"] }}
          </a-button>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { list } from "../../data/curd";

const t = translate("升级记录");
const tc = translate("公共模块");
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
