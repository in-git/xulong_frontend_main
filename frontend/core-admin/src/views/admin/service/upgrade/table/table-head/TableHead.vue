<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> {{ t["固件升级记录"] }}</template>

      <!-- <a-form :model="{}" :wrapper-col-props="{ span: 4 }" label-align="left" auto-label-width>
        <a-row :gutter="12">
          <a-col :span="6">
            <a-form-item field="value1" label="Value 1">
              <a-input v-model="form.value" allow-clear placeholder="please enter..." />
            </a-form-item>
          </a-col>
        </a-row>
      </a-form> -->

      <div>
        <div class="flex gc-12">
          <a-button type="primary" @click="list">
            {{ tc["刷新"] }}
            <template #icon>
              <IconPlus />
            </template>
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
