<template>
  <div>
    <a-form :model="form" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item :label="t['模板名称']">
          <a-input v-model="form.templateName"></a-input>
        </a-form-item>
        <Relevance></Relevance>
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
import { updateThemeComponent } from "@/api/service/theme-coms/theme.coms";
import translate from "@/hook/useTranslate";
import { list } from "../data/curd";
import { form, showForm } from "../data/form";
import Relevance from "./Relevance.vue";

const t = translate("模板模块");
const tc = translate("公共模块");
const loading = ref(false);
const submit = async () => {
  loading.value = true;
  if (form.value.templateId) {
    await resp(updateThemeComponent, form.value);
  }
  loading.value = false;
  list();
  showForm.value = false;
};
</script>

<style lang="scss" scoped></style>
