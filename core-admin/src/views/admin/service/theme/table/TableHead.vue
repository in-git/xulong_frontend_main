<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> {{ tc["列表"] }} </template>

      <a-form :model="{}" label-align="left" auto-label-width :wrapper-col-props="{ span: 8 }">
        <a-row>
          <a-col :span="8">
            <a-form-item :label="tc['名称']">
              <a-input
                v-model="query.themeName"
                allow-clear
                @clear="search"
                @keydown.enter="search"
              />
            </a-form-item>
            <a-form-item :label="tc['分类']">
              <a-radio-group
                v-model="query.category"
                allow-clear
                :options="themeCategoryList"
                @clear="search"
                @change="search"
              />
            </a-form-item>
            <a-form-item :label="tc['数据范围']">
              <Scope v-model="query.scope" @change="search"></Scope>
            </a-form-item>
            <div class="flex gc-12">
              <a-button type="primary" @click="create"> {{ tc["新增"] }}</a-button>
              <a-button @click="search"> {{ tc["刷新"] }}</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { ref, onMounted } from "vue";

import { create, getCategoryList, search } from "../data/curd";
import { query } from "../data/table";

const tc = translate("公共模块");

const themeCategoryList = ref();
onMounted(async () => {
  themeCategoryList.value = await getCategoryList();
});
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
