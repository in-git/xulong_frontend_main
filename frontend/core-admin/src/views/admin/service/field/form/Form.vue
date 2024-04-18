<template>
  <div>
    <a-form :model="form" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item label="字段名">
          <a-input v-model="form.fieldName"></a-input>
        </a-form-item>
        <a-form-item label="使用状态">
          <a-radio-group v-model="form.status" :options="isList"></a-radio-group>
        </a-form-item>
        <a-form-item label="类型">
          <a-radio-group v-model="form.fieldType" :options="filedOptions"></a-radio-group>
        </a-form-item>
        <a-button :loading="loading" long type="primary" html-type="submit"> 确定 </a-button>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { addField, updateField } from "@/api/service/field/field";
import { isList } from "@/data/system/selection";
import { resp } from "@/utils/form";
import { ref } from "vue";
import { list } from "../data/curd";
import { form, showForm } from "../data/form";
import { filedOptions } from "../data/options";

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
