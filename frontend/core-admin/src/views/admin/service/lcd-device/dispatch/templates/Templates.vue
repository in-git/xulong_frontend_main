<template>
  <div class="templates">
    <a-card :title="t['模板列表']" class="head">
      <template #extra>
        <a-input-search
          v-model="query.templateName"
          allow-clear
          @search="getList"
          @keydown.enter="getList"
        />
      </template>
      <div class="flex justify-between">
        <a-pagination
          :current="query.pageNum"
          :total="query.total!"
          size="mini"
          @change="onPageChange"
        />
        <a-button @click="getList">
          <IconRefresh />
        </a-button>
      </div>
    </a-card>

    <a-spin :loading="loading" class="w-100">
      <a-row :gutter="8">
        <a-col
          v-for="item in templateList"
          :key="item.templateId"
          :xs="{ span: 12 }"
          :lg="{ span: 12 }"
          :sm="{ span: 24 }"
          @click="selectItem(item)"
        >
          <a-card
            hoverable
            class="image-card w-100"
            :body-style="{ padding: '0 8px' }"
            :class="{ active: currentTemplate === item.templateId }"
          >
            <template #cover>
              <div class="text-center image">
                <a-image class="w-100" alt="dessert" height="100px" :src="item.imgSrc" />
              </div>
            </template>
            <a-card-meta :title="item.templateName">
              <template #description>
                <div>{{ item.resolutionDesc || "-" }}</div>
              </template>
            </a-card-meta>
          </a-card>
        </a-col>
      </a-row>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { listTemplate } from "@/api/service/template/template";
import { ITemplate } from "@/api/service/template/types";
import translate from "@/hook/useTranslate";
import { IQueryParams } from "@/interface/http/IAxios";
import { ref, watch } from "vue";
import { dispatchModal, form } from "../../data/form";
import { currentTemplate } from "../data/data";

const t = translate("LCD设备");
const templateList = ref<ITemplate[]>();

const loading = ref(false);
const query = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  templateName: "",
  orderByColumn: "template_id",
  isAsc: "desc"
});

const getList = async () => {
  try {
    loading.value = true;
    const data = await listTemplate(query.value);
    templateList.value = data.rows;
    query.value.total = data.total;
    loading.value = false;
  } catch (error) {
    loading.value = false;
  }
};

watch(dispatchModal, () => {
  if (!dispatchModal) return;
  query.value.resolutionId = form.value.resolutionId;
  currentTemplate.value = form.value.templateId!;
  getList();
});

const selectItem = (item: ITemplate) => {
  currentTemplate.value = item.templateId;
};
const onPageChange = (num: number) => {
  query.value.pageNum = num;
  getList();
};
</script>

<style lang="scss" scoped>
.templates {
  width: 400px;
  height: 100%;
  overflow-y: auto;
  overflow-x: hidden;
}
.head {
  position: sticky;
  top: 0;
  z-index: 10;
  margin-bottom: 12px;
}
.image-card {
  margin-bottom: 8px;
  .image {
    background-color: #f8f5f6;
  }
}

.active {
  border: 1px solid var(--primary);
}
</style>
