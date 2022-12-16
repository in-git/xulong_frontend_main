<template>
  <a-form
    title="网关管理系统"
    :model="formState"
    name="basic"
    :label-col="{ span: 8 }"
    :wrapper-col="{ span: 16 }"
    autocomplete="off"
    @finish="onFinish"
    @finishFailed="onFinishFailed"
  >
    <a-form-item :wrapper-col="{ offset: 8, span: 16 }">
      <h1 class="text-center text-nowrap">网关管理系统</h1>
    </a-form-item>

    <a-form-item label="用户名" name="username" :rules="[{ required: true, message: '必填' }]">
      <a-input v-model:value="formState.username" placeholder="输入账号" />
    </a-form-item>

    <a-form-item label="密码" name="password" :rules="[{ required: true, message: '必填' }]">
      <a-input-password v-model:value="formState.password" placeholder="输入密码" />
    </a-form-item>

    <a-form-item :wrapper-col="{ offset: 8, span: 16 }">
      <a-button type="primary" html-type="submit" block>登陆</a-button>
    </a-form-item>
  </a-form>
</template>
<script lang="ts" setup>
import { login } from "@/api/service/system";
import { message } from "ant-design-vue";

import { reactive } from "vue";
import { page } from "./bus";
interface FormState {
  username: string;
  password: string;
}
const formState = reactive<FormState>({
  username: "",
  password: ""
});
const onFinish = (values: any) => {
  console.log("Success:", values);
  login({
    ...formState
  })
    .then((res: any) => {
      console.log(res);
      if (res.code == 200) {
        message.success("成功返回");
      }
    })
    .catch((err) => {
      message.error("失败");
      page.value = "manager";
    });
};

const onFinishFailed = (errorInfo: any) => {
  console.log("Failed:", errorInfo);
};
</script>
<style lang="scss" scoped>
.login {
  width: 100vw;
  height: 100vh;
  background: linear-gradient(
    107.34deg,
    rgba(235, 0, 255, 0.03) 0.31%,
    rgba(0, 240, 255, 0.12) 100%
  );
  .inner {
    background: #ffffff;
    border: 5px solid #c2ebff;
    border-radius: 20px;
    width: 724px;
    height: 503px;
  }
}
</style>
