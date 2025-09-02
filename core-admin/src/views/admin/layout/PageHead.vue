<template>
  <div class="flex gap-4 justify-between p-4" :class="[`theme-${storeConfig.theme}`]">
    <div class="flex gap-4">
      <template v-if="!isYJT()">
        <div v-if="store.user.storeNo">{{ t["门店编号"] }} ：{{ store.user.storeNo }}</div>
        <!-- 需要添加门店名称 -->
        <div v-if="store.user.storeName">{{ t["门店名称"] }}：{{ store.user.storeName }}</div>
      </template>
    </div>
    <div class="flex gap-2">
      <a-popover position="br" trigger="click">
        <a-button shape="circle">
          <icon-translate :size="18" />
        </a-button>
        <template #content>
          <ul class="grid grid-cols-3 gap-4">
            <li
              v-for="item in langList"
              @click="updateUserLang(item.key)"
              class="cursor-pointer hover:bg-slate-100 p-2"
            >
              <div v-if="item.value === '中文'">Chinese</div>
              <div v-else>
                {{ item.value.replace(/[\u4e00-\u9fa5]/g, "") || item.value }}
              </div>
            </li>
          </ul>

          <div v-auth>
            <a-divider />
            <a-button-group>
              <a-button :href="langFile" download="file.xlsx" target="_blank">
                {{ t["翻译文件"] }}<icon-download />
              </a-button>
              <a-button @click="updateTranslationFile">
                {{ t["更新翻译"] }}
              </a-button>
            </a-button-group>
          </div>
        </template>
      </a-popover>

      <a-dropdown :popup-max-height="false" position="br">
        <a-button shape="circle" v-if="!isYJT()">
          <IconUser class="cursor-pointer" />
        </a-button>
        <a-button type="primary" v-else href="https://pricetag.ejtjq.com/#/dashboard">
          退出ESL配置
        </a-button>

        <template #content>
          <a-card :bordered="false" style="width: 300px">
            <h2 class="mb-4 mt-0">
              {{ store.user?.userName }}
            </h2>

            <div class="flex justify-between mb-2">
              <span>
                {{ t["门店编号"] }}
              </span>
              <span>
                {{ store.user?.storeNo }}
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
    </div>
  </div>
</template>

<script setup lang="ts">
import { logoff, updateFile } from "@/api/service/utils";

import { langList, updateUserLang } from "@/i18n";
import { useUploadFile } from "@/utils/file";

import { setProfile } from "@/api/service/user/utils";
import router from "@/router";
import { userStore } from "@/store/modules/user/user";
import { isYJT } from "@/utils/system";
import { storeConfig } from "../system/system";

const t = translate("系统主页");
const store = userStore();

const host = import.meta.env.VITE_BASEURL;

const userSetting = () => {
  router.push({
    name: "user-settings"
  });
};

const langFile = `${host}/profile/download/NEW_LANGUAGE_FILE.xlsx`;
const updateTranslationFile = async () => {
  const file = await useUploadFile(
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
  );
  const url = "/v2/sys/api/language";
  await updateFile(file, url);
};
onMounted(() => {
  setProfile();
});
</script>

<style lang="scss" scoped>
:deep(.arco-menu-inner) {
  padding: 0;
}
.theme-light {
  background-color: white;
  color: #333;
}
.theme-dark {
  background-color: #303030;
  color: white;
}
</style>
