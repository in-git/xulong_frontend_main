<template>
  <div>
    <a-input-search
      size="mini"
      v-model="queryParam.templateName"
      type="text"
      v-noPaste
      @keydown.enter="loadTemplate"
      @blur="loadTemplate"
      style="width: 140px;"
    />
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template/template";
import { ITemplate } from "@/api/service/template/types";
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

<style lang="scss" scoped></style>
