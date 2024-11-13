<template>
  <div>
    <a-form :model="form" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item :label="tc['分类名称']">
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
import { list } from "../data/curd";
import { form, showForm } from "../data/form";
import { addThemeCategory, updateCategory } from "@/api/service/theme/theme";

const tc = translate("公共模块");
const loading = ref(false);
const submit = async () => {
  loading.value = true;
  if (!form.value.categoryId) {
    await resp(addThemeCategory, form.value);
  } else {
    await resp(updateCategory, form.value);
  }
  loading.value = false;
  list();
  showForm.value = false;
};
</script>

<style lang="scss" scoped></style>
