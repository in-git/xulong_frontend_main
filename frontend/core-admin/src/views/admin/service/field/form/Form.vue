<template>
  <div>
    <a-form :model="form" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item :label="t['字段名称']">
          <a-input v-model="form.fieldName"></a-input>
        </a-form-item>
        <a-form-item :label="t['字段类型']">
          <a-radio-group v-model="form.fieldType" :options="filedOptions"></a-radio-group>
        </a-form-item>
        <a-button :loading="loading" long type="primary" html-type="submit">
          {{ tc["确定"] }}
        </a-button>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { addField, updateField } from "@/api/service/field/field";
import translate from "@/hook/useTranslate";
import { resp } from "@/utils/form";
import { ref } from "vue";
import { list } from "../data/curd";
import { form, showForm } from "../data/form";
import { filedOptions } from "../data/options";

const t = translate("商品字段");
const tc = translate("公共模块");
const loading = ref(false);
const submit = async () => {
  loading.value = true;
  if (!form.value.fieldId) {
    await resp(addField, form.value);
  } else {
    await resp(updateField, form.value);
  }
  loading.value = false;
  list();
  showForm.value = false;
};
</script>

<style lang="scss" scoped></style>
