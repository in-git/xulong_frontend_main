<template>
  <div class="template-list">
    <a-card :bordered="false">
      <template #title>
        <div class="card-header flex gc-4">
          <span>{{ t["模板列表"] }}</span>
          <a-tag>{{ form.resolutionDesc }}</a-tag>
        </div>
      </template>
      <template #extra>
        <div class="flex gc-4">
          <a-pagination
            simple
            :current="query.pageNum"
            :total="query.total"
            :page-size="query.pageSize"
            @change="pageChange"
          ></a-pagination>
        </div>
      </template>
      <a-input-search
        v-model="query.templateName"
        :placeholder="t['请输入模板名称']"
        class="mb-8"
        @keydown.enter="search"
        @search="search"
      ></a-input-search>
      <a-spin :loading="loading" class="w-100 h-100">
        <a-row>
          <a-col
            v-for="(item, key) in templateList"
            :key="key"
            :sm="{ span: 24 }"
            :lg="{ span: 12 }"
            :md="{ span: 12 }"
            class="cursor-pointer p-4"
            @click="selectItem(item)"
          >
            <a-card :class="{ active: form.templateId === item.templateId }">
              <a-image
                :src="item.imgSrc"
                width="100%"
                height="80px"
                :preview="false"
                :description="item.templateName"
              >
              </a-image>
            </a-card>
          </a-col>
        </a-row>
      </a-spin>
      <ul v-if="templateList.length === 0" class="grid-list">
        <a-empty />
      </ul>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { preview } from "@/api/service/priceTag/priceTag";
import { getTemplate, listTemplate } from "@/api/service/template/template";
import { ITemplate } from "@/api/service/template/types";
import translate from "@/hook/useTranslate";
import { IQueryParams } from "@/interface/http/IAxios";
import { onMounted, ref, watch } from "vue";
import { ENUM_DATA_SCOPE, ENUM_MAJOR } from "@/enum/system.enum";
import { form } from "../priceTag/data/form";
import { deviceMode, goodsList, selectedGoods, showDispatch } from "./form";

const t = translate("绑定下发");
const templateList = ref<Array<ITemplate>>([]);
const loading = ref(true);
const query = ref<Required<IQueryParams>>({
  pageSize: 10,
  templateId: "",
  pageNum: 1,
  total: 0,
  resolutionId: "",
  templateName: "",
  major: ENUM_MAJOR.MAIN,
  orderByColumn: "create_time",
  isAsc: "desc",
  scope: ENUM_DATA_SCOPE.ALL
});
const getList = async () => {
  try {
    loading.value = true;
    query.value.resolutionId = form.value.resolutionId || "";
    const { total, rows } = await listTemplate(query.value);
    templateList.value = rows.map((item) => {
      item.imgSrc += `?cache=${Math.random().toFixed(4)}`;
      return item;
    });
    query.value.total = total;
    loading.value = false;
  } catch (error) {
    loading.value = false;
  }
};

const pageChange = (num: number) => {
  query.value.pageNum = num;
  getList();
};

const selectItem = async (item: ITemplate) => {
  form.value.templateId = item.templateId!;

  if (!item.goodsList) {
    if (form.value.goodsList) {
      goodsList.value = form.value.goodsList;
      selectedGoods.value = [form.value.goodsList[0].value];
    }
  } else {
    goodsList.value = item.goodsList.map((e) => {
      form.value.goodsList.forEach((v) => {
        if (v.label === e.label) {
          e.value = v.value;
        }
      });
      return e;
    });
  }
  const { data } = await preview({
    templateId: form.value.templateId,
    goodsList: goodsList.value,
    tagCode: form.value.tagCode
  });

  form.value.imgSrc = data;
};

onMounted(async () => {
  query.value.resolutionId = form.value.resolutionId ?? "";
  query.value.templateName = "";
});

const search = () => {
  query.value.pageNum = 1;
  getList();
};
watch(showDispatch, async () => {
  if (deviceMode.value === "lcd" && form.value.templateId) {
    form.value.imgSrc = "";
    const data = await getTemplate(form.value.templateId);
    selectItem(data.data);
  }
  search();
});
</script>

<style lang="scss" scoped>
.active {
  border: 1px solid rgb(var(--primary-6));
  ::v-deep(.arco-image) {
    filter: opacity(1) !important;
  }
}
:deep(.arco-card-body) {
  height: 100%;
}
</style>
