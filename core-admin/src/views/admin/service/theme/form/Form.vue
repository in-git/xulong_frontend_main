<template>
  <div>
    <a-form :model="themForm" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item :label="t['名称']" field="themeName" required>
          <a-input v-model="themForm.themeName"></a-input>
        </a-form-item>

        <a-form-item v-if="!themForm.groupsId" :label="t['尺寸']">
          <a-select :key="themForm.themeId" v-model="resolutionId">
            <a-option
              v-for="(item, key) in resolutionList"
              :key="key"
              :value="item.resolutionId"
              @click="selectResolution(item)"
            >
              {{ item.description }}
            </a-option>
          </a-select>
        </a-form-item>

        <a-form-item required :label="t['缩放']" field="scale">
          <a-input-number v-model="themForm.scale" :step="0.1" :max="4" :min="0.1"></a-input-number>
        </a-form-item>

        <a-form-item required :label="t['是否共享']" field="share">
          <a-radio-group v-model="themForm.share" :options="isList"></a-radio-group>
        </a-form-item>

        <a-form-item :disabled="!!themForm.groupsId" required :label="t['分类']" field="category">
          <a-select v-model="themForm.category" :options="themeCategoryList"></a-select>
        </a-form-item>

        <a-form-item required :label="t['宽度']" field="width" disabled>
          <a-input-number v-model="themForm.width"></a-input-number>
        </a-form-item>

        <a-form-item required :label="t['高度']" field="height" disabled>
          <a-input-number v-model="themForm.height"></a-input-number>
        </a-form-item>

        <a-form-item disabled label="id">
          <a-input v-model="themForm.groupsId"></a-input>
        </a-form-item>
        <a-row>
          <a-button :loading="loading" type="primary" html-type="submit">
            {{ t["确定"] }}
          </a-button>
        </a-row>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { listResolution } from "@/api/service/resolution/resolution";
import { IResolution } from "@/api/service/resolution/types";
import { onMounted, ref } from "vue";

import { isList } from "@/data/system/selection";
import translate from "@/hook/useTranslate";
import { updateTheme } from "@/api/service/theme/theme";
import { resp } from "@/utils/form";
import { showBoard, showForm, themForm } from "../data/form";
import { getCategoryList } from "../data/curd";
import { componentList } from "../board/data/data";

const t = translate("公共模块");
const themeCategoryList = ref();
const loading = ref(false);
const resolutionId = ref();
const resolutionList = ref<IResolution[]>([]);

const submit = async () => {
  if (!themForm.value.themeId) {
    showBoard.value = true;
  } else {
    await resp(updateTheme, themForm.value);
  }
  componentList.value = [];
  showForm.value = false;
};
const selectResolution = (item: IResolution) => {
  themForm.value.width = item.width;
  themForm.value.height = item.height;
  themForm.value.scale = item.scale;
};

onMounted(async () => {
  if (!themForm.value.groupsId) {
    themeCategoryList.value = await getCategoryList();
    const data = await listResolution({
      pageNum: 1,
      pageSize: 30,
      mode: 1
    });
    resolutionList.value = data.rows;
  }
});
</script>

<style lang="scss" scoped></style>
