<template>
  <div class="user-info pb-8" v-if="show && !!userInfo" v-draggable="true">
    <div
      class="px-16 pt-4 pb-4 h-100 flex flex-col gr-2 text-center base-info"
      data-drag
    >
      <div class="avatar cursor-pointer flex flex-s" @click="updloadAvatar">
        <img
          :src="userInfo.avatar"
          v-if="showAvatar && userInfo.avatar"
          @error="showAvatar = false"
        />
        <x-icon name="person" size="28px" color="white" v-else></x-icon>
      </div>
      <div class="flex flex-col info align-center text-center gr-2">
        <div class="text-bold text-16">{{ userInfo.nickName }}</div>
        <div class="flex gc-4">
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
    <div class="mt-4 mb-3 px-16">
      <x-list-item class="files-share px-16">
        <div
          class="flex justify-between align-center"
          @click="openCommonDocument"
        >
          <span class="text-666"> 文件共享中心 </span>
          <x-icon name="arrow-right"></x-icon>
        </div>
      </x-list-item>
    </div>
    <div class="divider mb-4"></div>
    <div class="flex px-16">
      <div class="flex-1 text-12 logout" @click="exit">退出登陆</div>
      <div class="link flex-1" @click="onClose">
        <div class="text-12">关闭窗口</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { uploadAvatar } from "@/api/service/user";
import { commonDocument } from "@/plugins/common-document";
import { toast } from "@/plugins/toast";
import { getUserInfo, deleteUserInfo } from '@/store/modules/user/utils';
import { useUploadFile } from "@/utils/file";
import { isImage } from "@/utils/reg";
import { computed, ref } from "vue";
/**
 * todo:
 *
 * */
const openCommonDocument = () => {
  emits("update:show", false);
  commonDocument.value = true;
};
const showAvatar = ref(true);
const userInfo = computed(() => {
  return getUserInfo();
});
const emits = defineEmits(["update:show"]);
defineProps({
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
    userInfo.value.avatar = upload.data;
    toast("成功上传");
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
  .files-share {
    cursor: pointer;
    &:hover {
      background-color: $primary;
      * {
        color: white;
      }
    }
  }
  .base-info {
    background-color: #efefef;
  }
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
    width: 64px;
    height: 64px;
    border: 4px solid #eee;
    overflow: hidden;
    margin: 0 auto;
    border-radius: 50%;
    box-shadow: 0 0 5px #808080c2;
    img {
      width: 90%;
      height: 90%;
      border-radius: 50%;
    }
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
    line-height: 24px;
    white-space: nowrap;
    color: #777;
    cursor: pointer;
    opacity: 0.6;
    background-color: #999;
    color: white;
    border: 1px solid transparent;
    &:hover {
      background-color: #666;
      border: 1px solid #666;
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
