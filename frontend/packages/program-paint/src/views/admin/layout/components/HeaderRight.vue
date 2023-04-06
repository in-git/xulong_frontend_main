<template>
  <div class="flex gc-8 align-center">
    <a-dropdown :popup-max-height="false" position="bottom">
      <a-button size="mini">
        多语言
        <icon-caret-down />
      </a-button>
      <template #content>
        <a-doption>中文</a-doption>
      </template>
    </a-dropdown>
    <a-dropdown :popup-max-height="false" position="br">
      <a-avatar class="cursor-pointer" :size="32">
        <IconUser />
      </a-avatar>
      <template #content>
        <a-doption>设置</a-doption>
        <a-doption @click="logout">退出系统</a-doption>
      </template>
    </a-dropdown>
  </div>
</template>

<script setup lang="ts">
import { deleteUserInfo } from "@/store/modules/user/utils";
import { useRouter } from "vue-router";

/**
 * todo:
 *
 * */
 const router = useRouter();
const logout = () => {
  deleteUserInfo();

  router.push("/");
};
</script>

<style lang="scss" scoped></style>
