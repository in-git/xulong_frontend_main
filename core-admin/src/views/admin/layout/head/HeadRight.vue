<template>
  <div v-if="getToken()" class="flex gap-4 align-center">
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
            <a-divider />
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
        <a-card :bordered="false" style="width: 300px" :title="userInfo?.nickName">
          <div class="flex justify-between">
            <span> 账号 </span>
            <div>
              {{ userInfo?.userName }}
            </div>
          </div>
          <div class="flex justify-between">
            <span>
              {{ t["用户昵称"] }}
            </span>
            <div>
              {{ userInfo?.nickName }}
            </div>
          </div>
          <div class="flex justify-between">
            <span>
              {{ t["门店编号"] }}
            </span>
            <span>
              {{ userInfo?.storeNo }}
            </span>
          </div>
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
    <!-- <div v-if="visible">
      <a-modal v-model:visible="visible" width="800px" title="操作">
        <AuditVue />
      </a-modal>
    </div> -->

    <BatchUpdate></BatchUpdate>
  </div>
</template>

<script setup lang="ts">
import { logoff, updateFile } from "@/api/service/utils";

import { langList, updateUserLang } from "@/i18n";
import { getToken, getUserInfo } from "@/store/modules/user/utils";
import { useUploadFile } from "@/utils/file";
import { Message } from "@arco-design/web-vue";

import router from "@/router";
import BatchUpdate from "./batch-update/BatchUpdate.vue";

const t = translate("系统主页");
const userInfo = getUserInfo();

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
