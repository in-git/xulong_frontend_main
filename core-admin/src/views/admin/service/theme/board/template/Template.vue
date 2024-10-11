<template>
  <div class="template">
    <a-card class="container" :title="t['选择模板']">
      <template #extra>
        <a-button size="mini" @click="getTemplateList"> <icon-refresh /></a-button>
      </template>
      <a-spin class="w-100" :loading="loading">
        <a-grid :cols="2" :col-gap="4" :row-gap="4">
          <a-grid-item
            v-for="item in templateList"
            :key="item.templateId"
            @click="selectItem(item)"
          >
            <a-card :class="{ active: item.templateId === currentComponent?.id }">
              <template #cover>
                <img height="80" :src="item.imgSrc" style="object-fit: contain" />
              </template>
              <a-card-meta :title="item.templateName">
                <template #description>
                  {{ JSON.parse(item.templateData).stage.w }}
                  x
                  {{ JSON.parse(item.templateData).stage.h }}
                </template>
              </a-card-meta>
            </a-card>
          </a-grid-item>
        </a-grid>
      </a-spin>
      <a-pagination
        class="mt-8"
        :page-size="templateQuery.pageSize"
        :current="templateQuery.pageNum"
        :total="templateQuery.total!"
        @change="pageChange"
        @page-size-change="pageSizeChange"
      ></a-pagination>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listThemeComponents } from "@/api/service/theme-coms/theme.coms";
import { ThemeComponents } from "@/api/service/theme-coms/types";
import { IQuery } from "@/interface/http/IAxios";
import { Message } from "@arco-design/web-vue";
import { nanoid } from "nanoid";
import { onMounted, ref } from "vue";
import { ENUM_MAJOR } from "@/enum/system.enum";
import translate from "@/hook/useTranslate";
import { IStage } from "@/interface/shape/IStage";
import { themForm } from "../../data/form";
import { getMaxIndex } from "../data/actions";
import { componentList, currentComponent } from "../data/data";
import { DragBox } from "../data/types";

const templateList = ref<ThemeComponents[]>([]);

const t = translate("模板模块");
const loading = ref(false);
const templateQuery = ref<IQuery>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  major: ENUM_MAJOR.MAIN
});
const getTemplateList = async () => {
  loading.value = true;
  const data = await listThemeComponents(templateQuery.value);
  templateList.value = data.rows;
  templateQuery.value.total = data.total;
  loading.value = false;
};
/**
 * @description:
 *  1.往画布里面添加组件
 * @param {*} item
 */
const selectItem = (item: ThemeComponents) => {
  const data = JSON.parse(item.templateData);
  if (data.stage.w > themForm.value.width! || data.stage.h > themForm.value.height!) {
    Message.warning("该组件过大");
    return;
  }

  const target = componentList.value.find((e) => {
    if (e.placeholders) {
      return e.placeholders;
    }
    return false;
  });
  if (target) {
    Message.warning(`已存在视频组件，无法添加`);
    return;
  }
  const newItem: DragBox = {
    x: 0,
    y: 0,
    w: data.stage.w,
    h: data.stage.h,
    templateId: item.templateId,
    imageSrc: item.imgSrc,
    id: nanoid(),
    draggable: false,
    resizable: false,
    productIds: [],
    name: item.templateName,
    z: getMaxIndex() || 0 + 1,
    version: 1.0,
    scale: 1,
    placeholders: false
  };
  newItem.placeholders = data.stage.placeholders;
  componentList.value.push(newItem);
  currentComponent.value = newItem;
};

const pageChange = (num: number) => {
  templateQuery.value.pageNum = num;
  getTemplateList();
};
const pageSizeChange = (size: number) => {
  templateQuery.value.pageSize = size;
  getTemplateList();
};

onMounted(() => {
  getTemplateList();
});
</script>

<style lang="scss" scoped>
.template {
  width: 400px;
}
:deep(.arco-card) {
  height: 100%;
}
.container {
  & > :deep(.arco-card-body) {
    padding: 4px;
  }
}

.active {
  border: 1px solid var(--primary);
}
</style>
