<template>
  <div class="flex gc-8 align-center">
    <a-dropdown :popup-max-height="false" position="bottom">
      <a-button size="mini">
        {{ tr["语言选择"] }}
        <icon-caret-down />
      </a-button>
      <template #content>
        <a-doption @click="setLang(item.key)" v-for="item in langList">{{
          item.value
        }}</a-doption>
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
import axois from "axios";
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useI18n } from "vue-i18n";
import { onMounted } from "vue";
import { getLanguage, setLanguage } from "@/store/modules/system/system.utils";
const { locale, t, setLocaleMessage, getLocaleMessage } = useI18n();
const router = useRouter();
const tr = ref();
/**
 * todo:退出登陆
 *
 * */
const host = import.meta.env.VITE_BASEURL;
const langList = ref([] as Array<any>);
const logout = () => {
  deleteUserInfo();
  router.push("/");
};

onMounted(() => {
  const { message, local } = getLanguage();
  if (message) {
    setLocaleMessage(local, { ...message });
    tr.value = getLocaleMessage(local)["系统主页"];
  }else{
    setLang(local)
  }
  getLangList();
});
async function setLang(lang: string) {
  locale.value = lang;
  const url = `${host}/profile/language/${lang}.json`;
  const { data } = await axois.get(url);
  setLocaleMessage(lang, { ...data });
  tr.value = getLocaleMessage(lang)["系统主页"];
  setLanguage(locale.value, data);
}
/* 获取语言列表 */
async function getLangList() {
  const mapUrl = `${host}/profile/language/language.json`;
  const { data } = await axois.get(mapUrl);
  langList.value = data;
}
</script>

<style lang="scss" scoped></style>
