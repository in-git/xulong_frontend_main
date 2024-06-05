<template>
  <div>
    <a-form :model="themForm" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item label="主题名称" field="themeName" required>
          <a-input v-model="themForm.themeName"></a-input>
        </a-form-item>
        <a-form-item label="选择分类">
          <a-select></a-select>
        </a-form-item>
        <a-form-item label="选择分辨率">
          <a-select>
            <a-option
              v-for="(item, key) in sizeTable.data"
              :key="key"
              :value="item.sizeId"
              @click="selectResolution(item)"
            >
              {{ item.sizeDesc }}
            </a-option>
          </a-select>
        </a-form-item>
        <a-form-item required label="宽度" field="width" disabled>
          <a-input-number v-model="themForm.width"></a-input-number>
        </a-form-item>
        <a-form-item required label="高度" field="height" disabled>
          <a-input-number v-model="themForm.width"></a-input-number>
        </a-form-item>
        <a-button :loading="loading" long type="primary" html-type="submit"> 确定 </a-button>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { LibrarySize } from "@/api/service/library/types";
import { onMounted, ref } from "vue";
import { sizeList } from "../../library-size/data/curd";
import { sizeTable } from "../../library-size/data/table";
import { showBoard, showForm, themForm } from "../data/form";

const loading = ref(false);
const submit = async () => {
  showForm.value = false;
  showBoard.value = true;
};
const selectResolution = (item: LibrarySize) => {
  themForm.value.width = item.width;
  themForm.value.height = item.height;
};
onMounted(async () => {
  if (sizeTable.value.data.length === 0) {
    await sizeList();
  }
});
</script>

<style lang="scss" scoped></style>
