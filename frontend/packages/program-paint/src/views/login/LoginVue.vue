<template>
  <div class="login flex">
    <div class="login-background h-100"></div>
    <div class="login-form relative flex-1 flex flex-s">
      <div class="form">
        <h3 class="text-bold text-36 mb-4">旭龙物联</h3>
        <div class="text-999">
          广东旭龙物联科技股份有限公司成立于2006年 是一家从事自动识别技术和
          设备研发、生产、销售、服务为一
          体的高新科技企业，是国内条码识别领域挂牌企业先
        </div>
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
            label="username"
            :rules="[
              { required: true, message: 'Please input your username!' },
            ]"
          >
            <a-input v-model="formState.username" />
          </a-form-item>

          <a-form-item
            label="Password"
            name="password"
            :rules="[
              { required: true, message: 'Please input your password!' },
            ]"
          >
            <a-input-password v-model="formState.password" />
          </a-form-item>

          <a-form-item name="remember">
            <a-checkbox v-model:checked="formState.remember"
              >Remember me</a-checkbox
            >
          </a-form-item>

          <div>
            <a-button
              style="background-color: #111; color: white"
              long
              html-type="submit"
              :loading="loading"
            >
              登陆
            </a-button>
          </div>
        </a-form>
      </div>
      <!-- <div class="tips flex justify-between">
        <div>我们将使用你的localstoreage进行数据缓存</div>
        <div>
          <a-button ghost danger size="small" block html-type="submit">
            拒绝
          </a-button>
        </div>
      </div> -->
    </div>
  </div>
</template>

<script setup lang="ts">
import { getUserProfile, login } from "@/api/service/user";
import { clearToken, setToken, setUserInfo } from "@/store/modules/user/utils";
import { message } from "ant-design-vue";
import { ref } from "vue";
import { onMounted, reactive } from "vue";
import { useRouter } from "vue-router";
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
    router.push({
      path: "/home",
      query: {
        module: "home",
      },
    });
  }
  loading.value = false
};

const onFinishFailed = (errorInfo: any) => {
  message.warn("登陆失败");
};
onMounted(() => {
  clearToken();
});
</script>

<style lang="scss" scoped>
.login {
  width: 100vw;
  height: 100vh;
  position: relative;
  .login-form {
    min-width: 500px;
  }
  .login-background {
    width: 30%;
    min-width: clamp(400px, 40%, 600px);
    background-image: url("../../assets/image/login-background.webp");
    background-repeat: no-repeat;
    background-position: center;
    background-size: cover;
    background-color: #999;
  }
  .form {
    width: 300px;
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
