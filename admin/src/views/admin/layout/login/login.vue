<template>
  <div class="login w-full flex justify-center items-center">
    <div class="background absolute top-0 w-full h-full"></div>
    <div class="w-[400px]">
      <a-card>
        <a-form :model="formState" :rules="loginRules" autocomplete="off" layout="vertical" @finish="onFinish">
          <div class="text-[2rem] mb-4">
            {{ currentLang.title }}
          </div>
          <a-divider></a-divider>
          <a-form-item name="username" :label="currentLang.username">
            <a-input v-model:value="formState.username" allow-clear />
          </a-form-item>

          <a-form-item name:value="password" :label="currentLang.password">
            <a-input-password v-model="formState.password" />
          </a-form-item>
          <a-button block long html-type="submit" :loading="loading" type="primary" class="mt-8">
            {{ currentLang.login }}
          </a-button>
        </a-form>
      </a-card>
    </div>

    <div v-if="mode !== 'en'" class="beian">
      <a href="http://beian.miit.gov.cn" target="_blank" rel="nofollow">粤ICP备17118117号-3</a>
    </div>
  </div>
</template>

<script setup lang="ts">
import { loginTextInformation, loginRules } from "./data"

interface FormState {
  username: string
  password: string
}
const formState = ref<FormState>({
  username: "",
  password: "",
})
const loading = ref(false)
const mode = import.meta.env.VITE_LANG

const currentLang = ref({
  title: "ESL管理系统",
  login: "登录",
  username: "用户名",
  password: "密码"
})

if (mode === "zh") {
  currentLang.value = loginTextInformation.zh
} else {
  currentLang.value = loginTextInformation.en
}

const onFinish = async () => {
  loading.value = true
  try {

  } catch (error) {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.background {
  background: url("../../../../assets/image/background.webp");
  background-repeat: no-repeat;
  background-size: cover;
  background-position: center;
  filter: brightness(90%);
}

.login {
  height: 100vh;

}

.beian {
  position: fixed;
  bottom: 0;
  left: 0;
  background: black;
  text-align: center;
  width: 100%;
  z-index: 10;

  a {
    color: white;
  }
}
</style>
