<template>
  <div class="template">
    <a-card class="container">
      <a-tabs>
        <a-tab-pane key="template" title="选择模板">
          <a-grid :cols="2" :col-gap="4" :row-gap="4" class="grid-demo-grid">
            <a-grid-item
              v-for="item in templateList"
              :key="item.templateId"
              @click="selectItem(item)"
            >
              <a-card :class="{ active: item.templateId === currentComponent?.id }">
                <template #cover>
                  <img height="80" :src="item.imgSrc" style="object-fit: contain" />
                </template>
                <a-card-meta :title="item.templateName"> </a-card-meta>
              </a-card>
            </a-grid-item>
          </a-grid>
        </a-tab-pane>
      </a-tabs>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { listThemeComponents } from "@/api/service/theme-coms/theme.coms";
import { ThemeComponents } from "@/api/service/theme-coms/types";
import { IQueryParams } from "@/interface/http/IAxios";
import { nanoid } from "nanoid";
import { onMounted, ref } from "vue";
import { componentList, currentComponent } from "../data/data";

const templateList = ref<ThemeComponents[]>([]);

const templateQuery = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 10,
  total: 0
});
const getTemplateList = async () => {
  const data = await listThemeComponents(templateQuery.value);
  templateList.value = data.rows;
  templateQuery.value.total = data.total;
};
const selectItem = (item: ThemeComponents) => {
  const data = JSON.parse(item.templateData);

  const newItem = {
    x: 0,
    y: 0,
    w: data.stage.w,
    h: data.stage.h,
    templateId: item.templateId,
    imageSrc: item.imgSrc,
    id: nanoid()
  };
  componentList.value.push(newItem);
  console.log(newItem);

  currentComponent.value = newItem;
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
