<template>
  <div>
    <a-form :model="themForm" layout="vertical" @submit-success="submit">
      <a-card :bordered="false" title="EDIT">
        <template #extra>
          <a-button :loading="loading" long type="primary" html-type="submit"> 确定 </a-button>
        </template>
        <a-row :gutter="24">
          <a-col :span="12">
            <a-form-item label="主题名称" field="themeName" required>
              <a-input v-model="themForm.themeName"></a-input>
            </a-form-item>

            <a-form-item v-if="!themForm.themeId" label="选择分辨率">
              <a-select>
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

            <a-form-item required label="缩放" field="scale" disabled>
              <a-input-number
                v-model="themForm.scale"
                :step="0.1"
                :max="4"
                :min="0.1"
              ></a-input-number>
            </a-form-item>

            <a-form-item required label="宽度" field="width" disabled>
              <a-input-number v-model="themForm.width"></a-input-number>
            </a-form-item>

            <a-form-item required label="高度" field="height" disabled>
              <a-input-number v-model="themForm.height"></a-input-number>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <Relevance />
          </a-col>
        </a-row>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { listResolution } from "@/api/service/resolution/resolution";
import { IResolution } from "@/api/service/resolution/types";
import { onMounted, ref, watch } from "vue";
import { showBoard, showForm, themForm } from "../data/form";
import Relevance from "./Relevance.vue";

const loading = ref(false);

const resolutionList = ref<IResolution[]>([]);
const submit = async () => {
  showForm.value = false;
  showBoard.value = true;
};
const selectResolution = (item: IResolution) => {
  themForm.value.width = item.width;
  themForm.value.height = item.height;
  themForm.value.scale = item.scale;
};

onMounted(async () => {
  const data = await listResolution({
    pageNum: 1,
    pageSize: 30,
    mode: 1
  });
  resolutionList.value = data.rows;
});

watch(showForm, (v) => {
  if (v && themForm.value.themeId) {
    submit();
  }
});
</script>

<style lang="scss" scoped></style>
