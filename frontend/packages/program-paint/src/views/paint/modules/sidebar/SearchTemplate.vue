<template>
  <div class="search-template">
    <div class="flex">
      <input
        v-model="queryParam.templateName"
        type="text"
        v-noPaste
        placeholder="输入关键字"
        @keydown.enter="loadTemplate"
      />
      <x-icon name="search" @click="loadTemplate" pointer bg></x-icon>
    </div>
    <ul>
      <li></li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template/template";
import { ITemplate } from '@/api/service/template/types';
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";
import { ref } from "vue";
const emit = defineEmits(["onSearch"]);
const queryParam = ref<IQueryParams>({
  pageSize: 10,
  pageNum: 1,
  templateName: "",
});
/**
 * todo: 加载模板
 *
 * */
const loadTemplate = async () => {
  var result: ITableResponse<ITemplate> = await listTemplate(queryParam.value);
  if (!result.rows) return;
  emit("onSearch", result.rows);
};
</script>

<style lang="scss" scoped>
.search-template {
  width: 110px;
  border-radius: 2px;
  border: 1px solid #eee;
  line-height: 24px;
  margin-top: 3px;
  input {
    width: 100%;

    padding: 0 8px;
    margin: 0;
  }
}
</style>
