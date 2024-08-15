<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> 主题列表 </template>

      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
        auto-label-width
      >
        <a-row :gutter="12">
          <a-col :span="18">
            <div class="flex gc-12">
              <a-form-item label="主题名称">
                <a-input
                  v-model="query.themeName"
                  allow-clear
                  @clear="search"
                  @keydown.enter="search"
                />
              </a-form-item>
              <a-form-item label="主题分类">
                <a-select
                  v-model="query.category"
                  allow-clear
                  :options="themeCategoryList"
                  @clear="search"
                  @change="search"
                />
              </a-form-item>
              <a-form-item label="范围">
                <Scope v-model="query.scope" @change="search"></Scope>
              </a-form-item>
            </div>
          </a-col>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button @click="search"> {{ tc["刷新"] }}</a-button>
              <a-button type="primary" @click="search"> {{ tc["查询"] }}</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>

      <div class="flex justify-between">
        <div class="flex gc-12">
          <a-button type="primary" @click="create">
            {{ tc["新建"] }}
            <template #icon>
              <IconPlus />
            </template>
          </a-button>
          <a-button @click="list">{{ tc["刷新"] }}</a-button>
        </div>
        <a-button :disabled="keys.length !== 1" @click="func"> 设为解绑模版 </a-button>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import { ref, onMounted } from "vue";
import { themeFunc } from "@/api/service/theme/theme";
import { resp } from "@/utils/form";
import { create, getCategoryList, list, search } from "../data/curd";
import { keys, query } from "../data/table";

const tc = translate("公共模块");

const themeCategoryList = ref();
onMounted(async () => {
  themeCategoryList.value = await getCategoryList();
});

const func = () => {
  resp(themeFunc, keys.value[0]);
};
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
