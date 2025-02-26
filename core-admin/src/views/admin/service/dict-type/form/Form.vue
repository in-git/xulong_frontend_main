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
        <!-- <a-form-item :label="t['字典值']" field="dictValue">
          <a-input v-model="form.dictValue"></a-input>
        </a-form-item> -->
        <a-button :loading="loading" long type="primary" html-type="submit">
          {{ tc["确定"] }}
        </a-button>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { addDictType, updateDictType } from "@/api/service/dict/type/dict.type";

import { list } from "../data/curd";
import { form, showForm } from "../data/form";

const tc = translate("公共模块");
const t = translate("字典模块");
const loading = ref(false);
const submit = async () => {
  loading.value = true;
  console.log(form.value);

  if (!form.value.id) {
    await addDictType(form.value);
  } else {
    await updateDictType(form.value);
  }
  loading.value = false;
  list();
  showForm.value = false;
};
</script>

<style lang="scss" scoped></style>
