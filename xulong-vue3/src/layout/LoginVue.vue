<template>
  <div class="login-page" v-draggable="true">
    <div class="w-100 h-100 flex flex-col">
      <h2 data-drag class="flex justify-between px-4 align-center">
        <div>登陆</div>
        <x-icon
          name="x-lg"
          class="cursor-pointer"
          @click="showLogin = false"
        ></x-icon>
      </h2>
      <div class="login-content px-4 flex flex-col gr-4" v-if="!success">
        <div class="logo"></div>
        <div>
          <div class="text-bold text-14">用户名</div>
          <div class="mt-2">
            <input type="text" v-model="user.username" />
          </div>
        </div>
        <div>
          <div class="text-bold text-14">密码</div>
          <div class="mt-2">
            <input type="password" v-model="user.password" />
          </div>
        </div>
        <hr />
        <div>
          <div class="login-button" @click="loginIn">登陆</div>
        </div>
        <div class="flex justify-between align-center">
          <x-checkbox title="缓存账号"></x-checkbox>
          <span class="text-12 link">联系管理员</span>
        </div>
      </div>
      <!-- 登陆成功的逻辑 -->
      <div class="login-success flex flex-s" v-else>
        <div>
          <div class="text-center">
            <x-icon name="check-circle" size="36px" color="#06d6a0"></x-icon>
            <div class="mt-2 text-999">登陆成功</div>
          </div>
          <hr class="mb-4"/>
          <div>
            <x-button red>前往个人中心</x-button>
          </div>
          <div class="text-center">
            <x-button text>预览界面</x-button>
          </div>
        </div>
      </div>
    </div>

    <div class="footer flex flex-s">
      <div class="line"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getUserProfile, login } from "@/api/service/user";
import { clearToken, getToken, setToken } from "@/store/utils/user";
import { setUserInfo } from "@/store/utils/user";
import { ref } from "vue";
import { showLogin } from "./bus";
const success = ref(false);
const user = ref({
  username: "gz001",
  password: "yQUukZiRveNrIvjP",
});
/**
 * todo: 登陆,并获取用户信息
 *
 * */
const loginIn = async () => {
  var hasToken = getToken();
  if (!!hasToken) {
    /* 清空 */
    clearToken();
  }
  var tokenResult = await login(user.value.username, user.value.password);
  setToken(tokenResult.data.token);
  var userInfo = await getUserProfile();
  setUserInfo(userInfo.data.user);
  success.value = !success.value;
};
</script>

<style lang="scss" scoped>
.login-page {
  position: fixed;
  width: 300px;
  height: 500px;
  border: 1px solid #eee;
  overflow: hidden;
  border-radius: $radius-small;
  left: 50%;
  top: 50%;
  z-index: 52;
  transform: translate(-50%, -50%);
  hr {
    background-color: #eee;
    height: 1px;
    width: 100%;
    border: none;
  }
  h2 {
    line-height: 42px;
    background-color: $dark;
    color: white;
    border-bottom: 1px solid #000;
  }
  .login-content {
    flex: 1;
    background-color: white;
    padding: 16px 0;
    input {
      padding: 0;
      border: transparent 1px solid;
      background-color: #eee;
      text-align: center;
      width: 100%;
      line-height: $item-height;
      color: #777;
      border-radius: $radius-small;
      &:active,
      &:focus {
        background-color: white;
        border: 1px solid $primary;
      }
    }
    .login-button {
      line-height: $item-height;
      width: 100%;
      background-color: $primary;
      text-align: center;
      color: white;
      border-radius: $radius-small;
      cursor: pointer;
      &:hover {
        background-color: $primary;
      }
    }
    .link {
      color: $primary;
      cursor: pointer;
    }
  }
  .logo {
    width: 80px;
    height: 80px;
    background-color: #eee;
    margin: 0 auto;
    border-radius: 50%;
  }
  .footer {
    position: absolute;
    width: 100%;
    left: 0;
    bottom: 0;
    height: 32px;
    .line {
      background-color: $dark;
      height: 4px;
      width: 100px;
      border-radius: 5px;
    }
  }
}
.login-success {
  background-color: white;
  height: 100%;
}
</style>
