<template>
  <div v-if="getToken()" class="flex gc-24 align-center">
    <Developer />
    <a-button v-auth shape="circle" @click="visible = true">
      <IconCheck />
    </a-button>

    <a-dropdown position="bottom" trigger="click" :popup-max-height="300">
      <a-button shape="circle">
        <icon-translate :size="18" />
      </a-button>
      <template #content>
        <a-card style="width: 160px" :body-style="{ padding: '0' }" :bordered="false">
          <a-menu>
            <a-menu-item
              v-for="(item, key) in langList"
              :key="key"
              long
              @click="updateUserLang(item.key)"
            >
              <div v-if="item.value === '中文'">Chinese</div>
              <div v-else>
                {{ item.value.replace(/[\u4e00-\u9fa5]/g, "") }}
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
        </a-card>
      </template>
    </a-dropdown>

    <a-dropdown :popup-max-height="false" position="br">
      <a-button shape="circle">
        <IconUser class="cursor-pointer" />
      </a-button>

      <template #content>
        <a-card :bordered="false" style="width: 300px" :title="userInfo?.userName">
          <a-descriptions :column="1" :data="data"> </a-descriptions>
          <a-menu>
            <a-menu-item @click="userSetting">
              {{ t["个人中心"] }}
              <template #icon>
                <IconUser />
              </template>
            </a-menu-item>
            <a-menu-item @click="logoff">
              <template #icon>
                <IconLayout />
              </template>
              {{ t["退出登录"] }}
            </a-menu-item>
          </a-menu>
        </a-card>
      </template>
    </a-dropdown>
    <div v-if="visible">
      <a-modal v-model:visible="visible" width="800px" title="操作">
        <AuditVue v-if="userInfo?.admin" />
      </a-modal>
    </div>

    <BatchUpdate></BatchUpdate>
  </div>
</template>

<script setup lang="ts">
import { logoff, updateFile } from "@/api/service/utils";
import translate from "@/hook/useTranslate";
import { langList, updateUserLang } from "@/i18n";
import { getToken, getUserInfo } from "@/store/modules/user/utils";
import { useUploadFile } from "@/utils/file";
import { Message } from "@arco-design/web-vue";
import { ref } from "vue";
import router from "@/router";
import AuditVue from "./audit/Audit.vue";
import BatchUpdate from "./batch-update/BatchUpdate.vue";

import Developer from "./developer/Developer.vue";

const t = translate("系统主页");
const userInfo = getUserInfo();
const data = [
  {
    label: t.value["用户昵称"],
    value: userInfo?.nickName
  },
  {
    label: t.value["门店编号"],
    value: userInfo?.storeNo
  }
];

const visible = ref(false);

const host = import.meta.env.VITE_BASEURL;

const userSetting = () => {
  router.push({ name: "user-setting" });
};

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
</script>

<style lang="scss" scoped>
::v-deep(.arco-btn) {
  background: white;
  border: 1px solid #ddd;
}

:deep(.arco-menu-inner) {
  padding: 0;
}
</style>
