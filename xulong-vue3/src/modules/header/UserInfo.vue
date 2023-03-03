<template>
  <div class="user-info" v-if="show && !!userInfo" v-draggable="true">
    <div class="px-4 pt-4 pb-4 h-100 flex flex-col gr-2 text-center" data-drag>
      <div class="avatar cursor-pointer flex flex-s" @click="updloadAvatar">
        <img
          :src="userInfo.avatar"
          class="w-100"
          v-if="showAvatar && userInfo.avatar"
          @error="showAvatar = false"
        />
        <x-icon name="person" size="28px" color="white" v-else></x-icon>
      </div>
      <div class="flex flex-col info align-center text-center gr-2">
        <div class="text-bold text-16">{{ userInfo.nickName }}</div>
        <div class="flex gc-1">
          <div
            class="tag"
            v-for="item in userInfo.roles"
            :class="{ primary: item.admin }"
            :key="item"
          >
            {{ item.roleName }}
          </div>
        </div>
      </div>
      <div class="lh-24">
        <div class="text-666 text-12">{{ userInfo.userName }}</div>
        <div class="text-666 text-12">{{ userInfo.email }}</div>
        <div class="text-666 text-12">{{ userInfo.telephone }}</div>
      </div>
    </div>
    <div class="divider mb-4"></div>
    <div class="link" @click="onClose">
      <div class="text-12">关闭窗口</div>
    </div>
    <div class="logout" @click="exit">退出登陆</div>
  </div>
</template>

<script setup lang="ts">
import { updateUserProfile, uploadAvatar } from "@/api/service/user";
import { deleteUserInfo, getUserInfo } from "@/store/utils/user";
import { toBase64, useUploadFile } from "@/utils/file";
import { isImage } from "@/utils/reg";
import { computed, ref } from "vue";

const showAvatar = ref(true);
const userInfo = computed(() => {
  return getUserInfo();
});
const emits = defineEmits(["update:show"]);
const props = defineProps({
  show: Boolean,
});
/**
 * todo: 上传头像
 *
 * */
const updloadAvatar = async () => {
  var file = await useUploadFile();
  if (isImage(file.name)) {
    var upload = await uploadAvatar(file);
    console.log(upload);
  }
};
/**
 * todo: 关闭
 *
 * */
const onClose = () => {
  emits("update:show", false);
};
/**
 * todo: 清空所有用户数据,并退出
 *
 * */
const exit = () => {
  deleteUserInfo();
  onClose();
};
</script>

<style lang="scss" scoped>
.user-info {
  position: absolute;
  top: calc(100% + 16px);
  border-radius: $radius-small;
  right: 16px;
  width: 280px;
  background-color: white;
  z-index: 40;
  border: 1px solid #ddd;
  box-shadow: 0 0 25px #80808079;
  color: black;
  .avatar {
    width: 60px;
    height: 60px;
    margin: 0 auto;
    background-color: #eee;
    border-radius: 50%;
  }
  .info {
    line-height: 32px;
  }
  .tag {
    background-color: #666;
    color: white;
    display: inline-block;
    line-height: initial;
    width: fit-content;
    font-size: 12px;
    padding: 0 4px;
    border-radius: 2px;
  }
  .primary {
    background-color: $primary;
    color: white;
  }

  .lh-32 {
    line-height: 32px;
  }
  .lh-24 {
    line-height: 24px;
  }
  .divider {
    background-color: #eee;
    height: 1px;
    width: 100%;
  }
  .logout {
    line-height: 28px;
    height: 28px;
    background-color: #ea4c89;
    color: white;
    text-align: center;
    width: 100%;
    display: inline-block;
    cursor: pointer;
  }
  .link {
    text-align: center;
    line-height: 32px;
    height: 32px;
    color: #777;
    cursor: pointer;
    opacity: 0.6;
    &:hover {
      background-color: #eee;
      color: black;
    }
  }
}
.close-login {
  position: absolute;
  right: 5px;
  top: 5px;
  line-height: 24px;
  cursor: pointer;
  border-radius: 4px;
  &:hover {
    background-color: #eee;
  }
}
</style>
