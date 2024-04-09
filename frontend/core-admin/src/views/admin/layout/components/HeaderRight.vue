<template>
  <div class="flex gc-24 align-center">
    <a-tooltip :content="t['批量更新']">
      <a-button shape="circle" @click="showExcel = true">
        <IconFile />
      </a-button>
    </a-tooltip>

    <!-- <a-button type="text" @click="showFontModal = true">{{ tc["字体"] }}</a-button> -->
    <a-button v-auth shape="circle" @click="audit.visible = true"> <IconCheck /> </a-button>

    <a-dropdown position="bottom" trigger="click" :popup-max-height="300">
      <a-button shape="circle">
        <icon-translate :size="18" />
      </a-button>
      <template #content>
        <a-menu>
          <a-menu-item v-for="(item, key) in langList" :key="key" long @click="setLang(item.key)">
            <div v-if="item.value === '中文'">Chinese</div>
            <div v-else>
              {{ item.value }}
            </div>
          </a-menu-item>
          <a-menu-item v-auth>
            <a :href="langFile" download="file.xlsx" target="_blank">
              {{ t["翻译文件"] }}<icon-download />
            </a>
          </a-menu-item>
          <a-menu-item v-auth @click="updateTranslationFile">
            {{ t["更新翻译"] }}
          </a-menu-item>
        </a-menu>
      </template>
    </a-dropdown>

    <a-dropdown :popup-max-height="false" position="br">
      <a-button shape="circle">
        <div class="cursor-pointer"><IconUser /></div>
      </a-button>

      <template #content>
        <div class="user-info">
          <div>
            <div class="text-16">{{ userInfo?.userName }}</div>
            <div class="text-12 text-999">{{ userInfo?.telephone }}</div>
          </div>
          <a-divider margin="12px"></a-divider>
          <a-doption @click="showUserModal = true">
            <IconUser />
            {{ t["个人中心"] }}
          </a-doption>
          <a-doption @click="logout">
            <IconLayout />
            {{ t["退出登录"] }}
          </a-doption>
        </div>
      </template>
    </a-dropdown>

    <a-modal v-if="userInfo?.admin" v-model:visible="audit.visible" width="800px" title="操作">
      <Audit />
    </a-modal>

    <FontVue></FontVue>
  </div>
</template>

<script setup lang="ts">
import { updateFile } from "@/api/service/utils";
import translate from "@/hook/useTranslate";
import { getLangList, setLang } from "@/i18n";
import { userStore } from "@/store/modules/user/user";
import { getUserInfo } from "@/store/modules/user/utils";
import { useUploadFile } from "@/utils/file";
import { Message } from "@arco-design/web-vue";
import { computed, onBeforeMount, ref } from "vue";
import { showUserModal } from "../bus";

import { showExcel } from "../../function/excel/bus";
import FontVue from "../../function/font/Font.vue";
import Audit from "./Audit.vue";

const userInfo = computed(() => {
  return getUserInfo();
});

const t = translate("系统主页");
const audit = ref({
  visible: false
});

/**
 * 注释:退出登录
 *
 * */
const langList = ref([] as Array<any>);
const logout = () => {
  const store = userStore();
  localStorage.setItem("lang", "");
  store.$state.token = "";
  store.$state.userInfo = null;
  store.$state.nickname = "";

  window.location.reload();
};

const host = import.meta.env.VITE_BASEURL;
const langFile = `${host}/profile/download/NEW_LANGUAGE_FILE.xlsx`;
const updateTranslationFile = async () => {
  const file = await useUploadFile(
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
  );
  const url = "/v2/sys/api/language";
  const res = await updateFile(file, url);
  if (res.status === 200 && res.data.code === 200) {
    Message.success(res.data.msg);
  } else {
    Message.warning(res.data.msg);
  }
};

onBeforeMount(async () => {
  langList.value = await getLangList();
});
</script>

<style lang="scss" scoped>
.nav-button {
  background-color: #333;
  color: white;
  line-height: 32px;
  padding: 0 12px;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid transparent;
  user-select: none;
  &:hover {
    background-color: #444;
    border: 1px solid #000;
  }
}
.user-info {
  width: 160px;
  padding: 8px 16px;
}
::v-deep(.arco-btn) {
  background: white;
  border: 1px solid #ddd;
}
</style>
