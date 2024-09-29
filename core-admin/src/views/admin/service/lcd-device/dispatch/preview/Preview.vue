<template>
  <div class="preview flex-1 flex flex-col">
    <div class="pb-12">
      <div class="flex justify-between align-center">
        <h3>{{ t["预览"] }}</h3>
        <div class="flex g-4">
          <a-button type="primary" :disabled="!currentTemplate" @click="bound">
            {{ t["下发"] }}
          </a-button>
        </div>
      </div>
    </div>
    <div class="preview-container flex-1 flex gap-2">
      <div class="top-0 z-10 flex flex-col gap-4">
        <div v-for="(item, key) in themeList" :key="key" @click="selectTheme(item)">
          <a-image :preview="false" :height="120" :src="item.imgSrc"></a-image>
        </div>
      </div>
      <CanvasContainer
        v-if="componentList.length >= 0 && canvasConfig.themeId"
        v-model="currentComponent"
        v-model:scale="canvasConfig.scale"
        :data="componentList"
        :width="canvasConfig.width!"
        :height="canvasConfig.height!"
        :background="canvasConfig.background"
        @update:model-value="selectItem"
      >
      </CanvasContainer>
      <a-card v-else class="w-full">
        <a-empty> </a-empty>
      </a-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { boundMedia } from "@/api/service/lcd-device/lcd-device";
import { previewTheme } from "@/api/service/theme/theme";
import translate from "@/hook/useTranslate";
import { resp } from "@/utils/form";
import { watch, onUnmounted } from "vue";
import router from "@/router";
import { LcdTheme } from "@/api/service/theme/types";
import CanvasContainer from "../../../theme/board/canvas/CanvasContainer.vue";
import { dispatchModal, form } from "../../data/form";
import {
  canvasConfig,
  componentList,
  currentComponent,
  currentTemplate,
  previewToggle,
  selectedProductIds,
  themeList
} from "../data/data";
import { list } from "../../data/curd";
import { DragBox } from "../../../theme/board/data/types";
/* 给下面代码生成注释 */

const t = translate("LCD设备");
const clearData = () => {
  currentComponent.value = undefined;
  selectedProductIds.value = [];
  componentList.value = [];
};
/*
 * bound 函数，用于将媒体与当前选中的模板进行绑定
 */
const bound = async () => {
  // 构建请求数据
  const data = {
    // 当前选中的模板 ID
    themeId: currentTemplate.value,
    // 表单中的媒体 ID
    mediaId: form.value.mediaId,
    // 组件列表
    goodsList: componentList.value.map((e, i) => {
      return {
        label: String.fromCharCode(97 + i),
        value: e.productIds[0] || null
      };
    })
  };
  // 等待 boundMedia 接口响应
  await resp(boundMedia, data);
  await list();
  // 绑定完成后，关闭模态框
  dispatchModal.value = false;
  clearData();
};
const selectTheme = async (item: LcdTheme) => {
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

  const promiseArr = item.image?.map(async (e: any, i) => {
    const goodsId = ids[i];
    if (goodsId) {
      e.productIds = [goodsId];
      const data = await previewTheme(goodsId, e.templateId);
      e.imageSrc = `${data.data}`;
    }
    return e;
  });
  if (!promiseArr || promiseArr.length === 0) return;
  const data = await Promise.all(promiseArr);
  componentList.value = data;
  currentTemplate.value = item.themeId;
  // if (item.placeholders === "1") {
  //   selectedProductIds.value = item.productIds;
  // }
};
const selectItem = async (item: DragBox) => {
  console.log(item);

  if (!item.placeholders && item.placeholders === "0") {
    currentComponent.value = item;
    console.log(item);
  }
};

const preview = async () => {
  if (!currentComponent.value) return;
  const { data } = await previewTheme(
    selectedProductIds.value[0],
    currentComponent.value.templateId
  );
  currentComponent.value.imageSrc = data;
};
// const edit = () => {
//   router.push({
//     name: "theme",
//     query: {
//       id: `${currentTemplate.value}`
//     }
//   })
//   dispatchModal.value = false
// }
watch(previewToggle, () => {
  preview();
});

onUnmounted(() => {
  clearData();
});
</script>

<style lang="scss" scoped>
.preview {
  border: 1px solid #ddd;
  padding: 12px;
}

.preview-container {
  height: calc(100% - 52px);
  margin-top: 12px;
  border-bottom: 1px solid #ddd;
}
</style>
