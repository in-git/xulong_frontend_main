<template>
  <div class="login-container flex flex-s">
    <div class="login-form flex-1 flex flex-s">
      <div class="form">
        <h3 class="text-bold text-36 mb-4">{{ t['价签管理系统'] }}</h3>

        <a-divider></a-divider>

        <a-form
          :model="formState"
          autocomplete="off"
          @submit-success="onFinish"
          @submit-failed="onFinishFailed"
          layout="vertical"
        >
          <a-form-item
            field="username"
            :label="t['用户名']"
            :rules="[{ required: true, message: '' }]"
          >
            <a-input v-model="formState.username" />
          </a-form-item>

          <a-form-item
            name="password"
            :label="t['密码']"
            :rules="[{ required: true, message: '' }]"
          >
            <a-input-password v-model="formState.password" />
          </a-form-item>
          <a-divider />
          <div>
            <a-button
              style="background-color: #111; color: white"
              long
              html-type="submit"
              :loading="loading"
            >
              {{t['登陆']}}
            </a-button>
          </div>
        </a-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getUserProfile, login } from "@/api/service/user";
import translate from "@/hook/useTranslate";
import {
  clearToken,
  getToken,
  setToken,
  setUserInfo,
} from "@/store/modules/user/utils";
import { Message } from '@arco-design/web-vue';
import { ref } from "vue";
import { onMounted, reactive } from "vue";
import { useRouter } from "vue-router";

const t = translate("系统主页");
interface FormState {
  username: string;
  password: string;
  remember: boolean;
}
const loading = ref(false);
var router = useRouter();
const formState = reactive<FormState>({
  username: "gz001",
  password: "yQUukZiRveNrIvjP",
  remember: true,
});
const onFinish = async (values: any) => {
  loading.value = true;
  let result = await login(formState.username, formState.password);

  if (result.code === 200) {
    clearToken();
    setToken(result.data.token);
    const userInfo = await getUserProfile();
    setUserInfo(userInfo.data.user);
    gotoHome();
  }
  loading.value = false;
};
/**
 * todo: 去首页
 *
 * */
const gotoHome = () => {
  router.push({
    path: "/home",
    query: {
      module: "home",
    },
  });
};
const onFinishFailed = (errorInfo: any) => {
  Message.warning("登陆失败");
};
onMounted(() => {
  const token = getToken();
  if (token) {
    gotoHome();
    return;
  }
  clearToken();
});
</script>

<style lang="scss" scoped>
.login-container {
  width: 100vw;
  height: 100vh;
  position: relative;
  background-color: #f8f8f8;
  .login-form {
    background-color: white;
    width: 600px;
    height: 500px;
    position: absolute;
    margin: auto;
    box-shadow: 0 0 25px rgba(128, 128, 128, 0.185);
    border-radius: 12px;
  }
  .form {
    width: 400px;
  }

  .tips {
    position: absolute;
    bottom: 0;
    background-color: #222;
    color: white;
    width: 100%;
    line-height: 36px;
    padding: 0 24px;
  }
}
</style>
