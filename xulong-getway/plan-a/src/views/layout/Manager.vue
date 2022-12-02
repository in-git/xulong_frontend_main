<template>

  <a-form
    :model="formState"
    name="basic"
    :label-col="{ span: 8 }"
    :wrapper-col="{ span: 16 }"
    autocomplete="off"
    @finish="onFinish"
    @finishFailed="onFinishFailed"
  >
    <a-form-item label="基站ID" name="tagCode" :rules="[{ required: true, message: '必填' }]">
      <a-input v-model:value="formState.username" />
    </a-form-item>

    <a-form-item label="目标服务地址" name="ip" :rules="[{ required: true, message: '必填' }]">
      <a-input v-model:value="formState.password" />
    </a-form-item>

    <a-form-item label="MAC地址" name="ip" :rules="[{ required: true, message: '必填' }]">
      <a-input v-model:value="formState.mac" disabled />
    </a-form-item>

    <a-form-item label="固件版本" name="versions" :rules="[{ required: true, message: '必填' }]">
      <a-input v-model:value="formState.versions" disabled />
    </a-form-item>

    <a-form-item :wrapper-col="{ offset: 8, span: 16 }">
      <a-button type="primary" html-type="submit" block>Submit</a-button>
    </a-form-item>
  </a-form>
</template>
<script lang="ts" setup>
import { reactive } from "vue";

const formState = reactive({
  username: "",
  password: "",
  mac: "",
  versions: ""
});
const onFinish = (values: any) => {
  console.log("Success:", values);
};

const onFinishFailed = (errorInfo: any) => {
  console.log("Failed:", errorInfo);
};
</script>
