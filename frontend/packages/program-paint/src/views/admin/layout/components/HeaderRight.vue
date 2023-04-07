<template>
  <div class="flex gc-8 align-center">
    <a-dropdown :popup-max-height="false" position="bottom">
      <a-button size="mini">
        <!-- {{ message["语言选择"] }} -->
        {{ t["语言选择"] }}
        <icon-caret-down />
      </a-button>
      <template #content>
        <a-doption @click="setLang(item.key)" v-for="item in langList">
          {{ item.value }}
        </a-doption>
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
import { ref } from "vue";
import { useRouter } from "vue-router";
import { onMounted } from "vue";
import { getLangList, setLang } from "@/i18n";
import { getLanguage } from "@/store/modules/system/system.utils";
import translate from "@/hook/useTranslate";

const router = useRouter();
const t = translate("系统主页");
/**
 * todo:退出登陆
 *
 * */
const langList = ref([] as Array<any>);
const logout = () => {
  deleteUserInfo();
  router.push("/");
};

onMounted(async () => {
  langList.value = await getLangList();
  const { message, local } = getLanguage();
  if (message) {
    setLang(local);
  } else {
    setLang("zh");
  }
});
</script>

<style lang="scss" scoped></style>
