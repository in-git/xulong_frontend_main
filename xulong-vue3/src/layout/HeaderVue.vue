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
          <input type="text" :value="stageConfig.templateName" />
        </span>
        <x-icon pointer @click="randomName" name="arrow-repeat" class="ml-2" size="16px"></x-icon>
      </div>
      <div class="flex-1 flex justify-right">
        <!-- 个人中心 -->
        <div class="pr-4 relative">
          <div class="user flex flex-s cursor-pointer" @click="displayUserInfo">
            <x-icon name="person" size="16px"></x-icon>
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
import { stageConfig } from "@/store/static/stage";
import { nanoid } from 'nanoid';

/**
 * todo: 打开用户信息,如果登陆了，就显示用户信息，否则提示登陆
 *
 * */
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
const randomName = ()=>{
  stageConfig.value.templateName=nanoid().slice(0,5)
}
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
    border: 1px solid #eee;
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
