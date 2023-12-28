<template>
  <div class="login-container flex flex-d">
    <div class="background"></div>
    <div class="login-form">
      <div class="form h-100">
        <div class="text-24 mb-24" style="color: #030303">
          {{ lang.logo }}
        </div>

        <a-form
          :model="formState"
          autocomplete="off"
          layout="vertical"
          size="large"
          @submit="onFinish"
        >
          <a-space direction="vertical" fill :size="16">
            <a-form-item
              field="username"
              :label="lang.username"
              :rules="[{ required: true, message: '', maxLength: 16 }]"
            >
              <a-input v-model="formState.username" />
            </a-form-item>

            <a-form-item
              name="password"
              :label="lang.password"
              :rules="[{ required: true, message: '' }]"
            >
              <a-input-password v-model="formState.password" />
            </a-form-item>
            <a-button
              long
              html-type="submit"
              :loading="loading"
              size="large"
              type="primary"
              class="mt-24"
            >
              {{ lang.login }}
            </a-button>
          </a-space>
        </a-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
  import { getUserProfile, login } from '@/api/service/user';
  import { setLang } from '@/i18n';
  import {
    clearToken,
    getToken,
    setToken,
    setUserInfo,
  } from '@/store/modules/user/utils';
  import { Message } from '@arco-design/web-vue';
  import { ref, onMounted } from 'vue';
  import { useRoute, useRouter } from 'vue-router';

  interface FormState {
    username: string;
    password: string;
    remember: boolean;
  }

  const mode = import.meta.env.MODE;

  const lang = ref({
    logo: 'ESL管理系统',
    login: '登录',
    username: '用户名',
    password: '密码',
  });

  const zh = {
    logo: 'ESL管理系统',
    login: '登录',
    username: '用户名',
    password: '密码',
  };

  const eng = {
    logo: 'ESL Management System',
    login: 'Login',
    username: 'Username',
    password: 'Password',
  };

  if (mode === 'eng') {
    lang.value = eng;
  } else {
    lang.value = zh;
  }

  const router = useRouter();
  const route = useRoute();
  const loading = ref(false);
  const isProduction = import.meta.env.VITE_APP_MODE === 'development';
  /**
   * 注释: 去首页
   *
   * */
  const gotoHome = () => {
    router.push({
      path: '/home',
    });
  };

  onMounted(async () => {
    const token = route.query.token as string;
    if (getToken()) {
      gotoHome();
      return;
    }
    if (!token) return;
    if (token.length > 0) {
      setToken(token);
      const userInfo = await getUserProfile();
      setUserInfo(userInfo.data.user);
      setLang(userInfo.data.user.lang);
      gotoHome();
    }
  });
  const formState = ref<FormState>({
    username: '',
    password: '',
    remember: true,
  });
  /* 开发环境不显示密码 */

  if (!isProduction) {
    formState.value = {
      username: '',
      password: '',
      remember: true,
    };
  } else {
    formState.value = {
      username: 'gz001',
      password: '430490',
      remember: true,
    };
  }

  const onFinish = async (val: any) => {
    if (val.errors) {
      return;
    }
    loading.value = true;
    try {
      const result = await login(
        formState.value.username,
        formState.value.password
      );

      if (result.code === 200) {
        clearToken();
        setToken(result.data.token);
        const userInfo = await getUserProfile();
        setUserInfo(userInfo.data.user);
        setLang(userInfo.data.user.lang);
        gotoHome();
      }
      loading.value = false;
    } catch (error) {
      loading.value = false;
    }
  };

  const onFinishFailed = (errorInfo: any) => {
    Message.warning('登录失败');
  };
</script>

<style lang="scss" scoped>
  .background {
    position: absolute;
    width: 100%;
    height: 100%;
    left: 0;
    top: 0;
    background: url('../../assets/image/background.webp');
    background-repeat: no-repeat;
    background-size: cover;
    filter: brightness(90%);
    z-index: -1;
  }
  .login-container {
    width: 100vw;
    height: 100vh;
    position: relative;
    .login-form {
      background-color: white;
      backdrop-filter: blur(2px);
      margin: auto;
      padding: 40px;
      border-radius: 12px;
      height: 500px;
      box-shadow: 0 4px 20px #00368014;
    }
    .form {
      width: 400px;
    }
  }
</style>
