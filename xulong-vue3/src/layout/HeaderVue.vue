<template>
  <div class="layout-header">
    <div class="flex justify-between align-center">
      <div class="flex flex-1">
        <div class="mr-4 flex gc-1 x-button px-4 align-center">
          <x-icon name="house"></x-icon>
          <span>返回</span>
        </div>

        <!-- 顶部图形工具栏 -->
      </div>
      <div class="flex align-center">
        <span>
          <input type="text" v-model="stageConfig.name" v-noPaste />
        </span>
        <x-icon
          pointer
          @click="randomName"
          name="arrow-repeat"
          class="ml-2"
          size="16px"
        ></x-icon>
      </div>
      <div class="flex-1 flex justify-right">
        <!-- 个人中心 -->
        <div class="pr-4 relative">
          <div class="user flex flex-s cursor-pointer" @click="displayUserInfo">
            <x-icon
              name="person"
              size="16px"
              v-if="!userInfo || !imageError"
            ></x-icon>
            <img :src="userInfo.avatar" v-else @error="imageError = true" />
          </div>

          <UserInfo v-model:show="showUserInfo" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import UserInfo from "@/modules/header/UserInfo.vue";
import { getToken } from "@/store/utils/user";
import { getUserInfo } from "@/store/utils/user";
import { showLogin, showUserInfo } from "./bus";
import { stageConfig } from "@/data/bus/stage";
import { nanoid } from "nanoid";
import { computed, ref } from "vue";
/**
 * todo: 打开用户信息,如果登陆了，就显示用户信息，否则提示登陆
 *
 * */
const imageError = ref(false);
const userInfo = computed(() => {
  return getUserInfo();
});
const displayUserInfo = () => {
  var userInfo = getUserInfo();
  var isExist = getToken();
  if (!isExist) {
    showLogin.value = true;
  } else if (userInfo) {
    showUserInfo.value = true;
  }
};

/**
 * todo: 随机名字
 *
 * */
const randomName = () => {
  stageConfig.value.name = nanoid().slice(0, 5);
};
</script>

<style lang="scss" scoped>
.layout-header {
  line-height: 48px;
  height: 48px;
  background-color: #333;
  color: white;
  .user {
    width: 28px;
    height: 28px;
    border-radius: 50%;
    padding: 2px;
    border: 1px solid #eee;
    img {
      border-radius: 50%;
      width: 100%;
      height: 100%;
    }
  }
  input {
    color: white;
    text-align: center;
    font-size: 14px;
    font-weight: bold;
    line-height: $item-height;
    border-radius: $radius-small;
    &:hover,
    &:focus,
    &:active {
      background-color: #999;
    }
  }
}
</style>
