<template>
  <div class="templates">
    <a-card :title="t['模板列表']" class="head">
      <template #extra>
        <a-input-search
          v-model="query.themeName"
          allow-clear
          @search="getList"
          @keydown.enter="getList"
        />
      </template>
      <div class="flex justify-between mb-12">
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
      <div class="flex text-nowrap gc-8 align-center my-12">
        <div>分类</div>
        <a-select
          v-model="query.category"
          allow-clear
          :options="themeCategoryList"
          @change="getList"
        >
        </a-select>
      </div>
      <a-spin :loading="loading" class="w-100">
        <a-row :gutter="8">
          <a-col
            v-for="item in templateList"
            :key="item.themeId"
            :xs="{ span: 12 }"
            :lg="{ span: 12 }"
            :sm="{ span: 24 }"
            @click="selectItem(item)"
          >
            <a-card
              hoverable
              class="image-card w-100"
              :body-style="{ padding: '0 8px' }"
              :class="{ active: currentTemplate === item.themeId }"
            >
              <template #cover>
                <div class="text-center image">
                  <a-image class="w-100" alt="dessert" height="100px" :src="item.imgSrc" />
                </div>
              </template>
              <a-card-meta :title="item.themeName"> </a-card-meta>
            </a-card>
          </a-col>
        </a-row>
      </a-spin>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listTheme, previewTheme } from "@/api/service/theme/theme";
import { LcdTheme } from "@/api/service/theme/types";
import translate from "@/hook/useTranslate";
import { IQueryParams } from "@/interface/http/IAxios";
import { ref, watch, onMounted } from "vue";
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
import { dispatchModal, form } from "../../data/form";
import { canvasConfig, componentList, currentComponent, currentTemplate } from "../data/data";
import { getCategoryList } from "../../../theme/data/curd";

const themeCategoryList = ref();
const t = translate("LCD设备");
const templateList = ref<LcdTheme[]>();
const loading = ref(false);
const query = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  isAsc: "desc",
  themeName: "",
  scope: ENUM_DATA_SCOPE.ALL
});

const getList = async () => {
  try {
    loading.value = true;
    const data = await listTheme(query.value);
    templateList.value = data.rows;
    query.value.total = data.total;
    loading.value = false;
  } catch (error) {
    loading.value = false;
  }
};

watch(dispatchModal, () => {
  if (!dispatchModal.value) return;
  query.value.resolutionId = form.value.resolutionId;
  currentTemplate.value = form.value.templateId!;
  getList();
});
onMounted(async () => {
  themeCategoryList.value = await getCategoryList();
});
const selectItem = async (item: LcdTheme) => {
  canvasConfig.value.themeId = item.themeId;
  canvasConfig.value.width = item.width!;
  canvasConfig.value.height = item.height!;
  canvasConfig.value.scale = item.scale!;
  canvasConfig.value.background = item.background;
  currentComponent.value = undefined;

  const ids = componentList.value
    .map((e) => {
      const id = e.productIds[0];
      if (id) {
        return id;
      }
      return null;
    })
    .filter((e) => e !== "null" || !e);

  const promiseArr = item.image.map(async (e: any, i) => {
    const goodsId = ids[i];
    if (goodsId) {
      e.productIds = [goodsId];
      const data = await previewTheme(goodsId, e.templateId);
      e.imageSrc = `${data.data}`;
    }
    return e;
  });
  const data = await Promise.all(promiseArr);
  componentList.value = data;
  currentTemplate.value = item.themeId;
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
