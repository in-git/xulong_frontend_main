<template>
  <div>
    <a-form :model="form" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item label="主题名称">
          <a-input></a-input>
        </a-form-item>
        <a-form-item label="选择分类">
          <a-select></a-select>
        </a-form-item>
        <a-form-item label="选择分辨率">
          <a-select />
        </a-form-item>
        <a-button :loading="loading" long type="primary" html-type="submit"> 确定 </a-button>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { list } from "../data/curd";
import { form, showBoard, showForm } from "../data/form";

const loading = ref(false);
const submit = async () => {
  loading.value = true;
  if (form.value.id) {
    // await resp(undefined, form.value);
  } else {
    // await resp(undefined, form.value);
  }
  showBoard.value = true;
  loading.value = false;
  list();
  showForm.value = false;
};
</script>

<style lang="scss" scoped></style>
