<template>
  <div class="layout-header">
    <div class="flex justify-between align-center px-4">
      <div class="flex flex-1">
        <div class="mr-4 flex gc-4 x-button px-16 align-center">
          <a-button shape="circle" size="mini" type="secondary" @click="goBack">
            <IconHome />
          </a-button>
        </div>

        <!-- 顶部图形工具栏 -->
      </div>
      <div class="flex align-center gc-4">
        <span>
          <input type="text" v-model="stageConfig.name" v-noPaste />
        </span>
        <IconRefresh class="cursor-pointer" :size="20" @click="randomName" />
      </div>
      <div class="flex-1 flex justify-right">
        <!-- 个人中心 -->
        <!-- <div class="pr-4 relative">
          <div class="flex flex-s cursor-pointer" @click="displayUserInfo">
            <a-avatar :size="32">
              <IconUser />
            </a-avatar>
          </div>
          <UserInfo v-model:show="showUserInfo" />
        </div> -->
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import UserInfo from "@/views/paint/modules/header/UserInfo.vue";
import { showLogin, showUserInfo } from "./bus";
import { stageConfig } from "@/data/bus/stage";
import { nanoid } from "nanoid";
import { getUserInfo, getToken } from "@/store/modules/user/utils";
import { useRouter } from "vue-router";
import { Modal } from "@arco-design/web-vue";
import { shapeList } from "@/data/bus/shapes";
import translate from "@/hook/useTranslate";

const t = translate("模板模块");
/**
 * todo: 打开用户信息,如果登陆了，就显示用户信息，否则提示登陆
 *
 * */
const router = useRouter();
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
 * todo:
 *
 * */
const goBack = () => {
  Modal.warning({
    title: t.value["是否退出"],
    onOk() {
      shapeList.value = [];
      router.push("/home?module=template");
    },
    content: t.value["请保存后退出"],
  });
};
/**
 * todo: 随机名字
 *
 * */
const randomName = () => {
  stageConfig.value.id = "";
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
    background-color: #999;
  }
}
</style>
