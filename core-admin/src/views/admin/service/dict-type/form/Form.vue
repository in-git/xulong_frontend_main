<template>
  <div>
    <a-form :model="form" layout="vertical" @submit-success="submit">
      <a-card :bordered="false">
        <a-form-item :label="t['字典名称']" field="dictName" required>
          <a-input v-model="form.dictName"></a-input>
        </a-form-item>
        <a-form-item :label="t['字典类型']" field="dictType" required>
          <a-input v-model="form.dictType"></a-input>
        </a-form-item>
        <a-form-item :label="t['字典值']" field="dictValue" required>
          <a-input v-model="form.dictValue"></a-input>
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
import { addDictType, updateDictType } from "@/api/service/dict/type/dict.type";
import translate from "@/hook/useTranslate";
import { list } from "../data/curd";
import { form, showForm } from "../data/form";

const tc = translate("公共模块");
const t = translate("字典模块");
const loading = ref(false);
const submit = async () => {
  loading.value = true;
  if (!form.value.dictId) {
    await resp(addDictType, form.value);
  } else {
    await resp(updateDictType, form.value);
  }
  loading.value = false;
  list();
  showForm.value = false;
};
</script>

<style lang="scss" scoped></style>
