<template>
  <div>
    <a-form :model="form" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item label="设备ID">
          <a-input v-model="form.mediaId" :max-length="16" allow-clear></a-input>
        </a-form-item>
        <a-form-item label="区域">
          <a-input v-model="form.location" allow-clear></a-input>
        </a-form-item>
        <a-form-item label="MAC地址">
          <a-input v-model="form.mac" allow-clear></a-input>
        </a-form-item>
        <a-form-item label="尺寸选择">
          <a-select
            v-model="form.resolutionId"
            allow-clear
            :options="librarySizeOptions"
          ></a-select>
        </a-form-item>
        <a-button :loading="loading" long type="primary" html-type="submit"> 确定 </a-button>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { createMedia, updateMedia } from "@/api/service/lcd-device/lcd-device";
import { resp } from "@/utils/form";
import { onMounted, ref } from "vue";
import { getTagSize, list } from "../data/curd";
import { form, showForm, sizeResetForm } from "../data/form";
import { librarySizeOptions } from "../data/table";

const loading = ref(false);
const submit = async () => {
  loading.value = true;
  if (form.value.mediaId) {
    await resp(updateMedia, form.value);
  } else {
    await resp(createMedia, form.value);
  }
  loading.value = false;
  list();
  sizeResetForm();
  showForm.value = false;
};

onMounted(() => {
  getTagSize();
});
</script>

<style lang="scss" scoped></style>
