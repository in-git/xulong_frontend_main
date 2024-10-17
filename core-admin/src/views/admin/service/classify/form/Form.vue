<template>
  <div>
    <a-form :model="form" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item :label="tc['分类名称']" required name="categoryName">
          <a-input v-model="form.categoryName"></a-input>
        </a-form-item>
        <a-button :loading="loading" long type="primary" html-type="submit">
          {{ tc["确定"] }}
        </a-button>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { resp } from "@/utils/form";
import { ref } from "vue";
import { addCategory, updateCategory } from "@/api/service/classify/classify";
import translate from "@/hook/useTranslate";
import { list } from "../data/curd";
import { form, showForm } from "../data/form";

const tc = translate("公共模块");
const loading = ref(false);
const submit = async () => {
  loading.value = true;
  if (form.value.categoryId) {
    await resp(updateCategory, form.value);
  } else {
    await resp(addCategory, form.value);
  }
  loading.value = false;
  await list();
  showForm.value = false;
};
</script>

<style lang="scss" scoped></style>
