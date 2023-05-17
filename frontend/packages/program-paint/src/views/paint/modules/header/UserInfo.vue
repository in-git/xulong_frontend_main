<template>
  <div class="user-info" v-if="show && !!userInfo" v-draggable="true">
    <div
      class="p-16 flex flex-col gr-4 text-center base-info"
      data-drag
    >
      <div>
        <a-avatar :size="64">
          <IconUser />
        </a-avatar>
      </div>
      <div class="flex flex-col info align-center text-center gr-4">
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
    <!-- <div class="mt-4 mb-4 px-16">
      <x-list-item class="files-share px-16">
        <div
          class="flex justify-between align-center"
          @click="openCommonDocument"
        >
          <span class="text-666"> 文件共享中心 </span>
          <x-icon name="arrow-right"></x-icon>
        </div>
      </x-list-item>
    </div> -->
    <!-- <a-divider class="mb-16 mt-6" /> -->
    <div class="flex">
      <!-- <div class="flex-1 text-12 logout" @click="exit">退出登陆</div> -->
      <div class="link flex-1" @click="onClose">
        <div class="text-12">关闭窗口</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { commonDocument } from "@/plugins/common-document";
import { getUserInfo, deleteUserInfo } from "@/store/modules/user/utils";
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

  .lh-24 {
    line-height: 24px;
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
</style>
