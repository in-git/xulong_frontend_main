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
    <a-button @click="updateTranslationFile" size="mini">
      {{ t["更新翻译"] }}
    </a-button>
    <a-dropdown :popup-max-height="false" position="br">
      <a-avatar class="cursor-pointer" :size="32">
        <IconUser />
      </a-avatar>
      <template #content>
        <a-doption>
          <a :href="langFile" download="file.xlsx" target="_blank">
            {{ t["翻译文件"] }}</a
          >
        </a-doption>
        <a-doption @click="logout">{{ t['退出登录'] }}</a-doption>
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
import translate from "@/hook/useTranslate";
import { useUploadFile } from "@/utils/file";
import { updateFile } from "@/api/service/utils";
import { Message } from "@arco-design/web-vue";
import { onBeforeMount } from "vue";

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
/**
 * todo:
 *
 * */
const host = import.meta.env.VITE_BASEURL;
const langFile = `${host}/profile/download/NEW_LANGUAGE_FILE.xlsx`;
const updateTranslationFile = async () => {
  const file = await useUploadFile(
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
  );
  const url = "/v2/sys/api/language";
  const res = await updateFile(file, url);
  console.log(res);
  if (res.status === 200 && res.data.code === 200) {
    Message.success("操作成功");
  } else {
    Message.warning(res.data.msg);
  }
};
onBeforeMount(async () => {
  langList.value = await getLangList();
});
</script>

<style lang="scss" scoped></style>
