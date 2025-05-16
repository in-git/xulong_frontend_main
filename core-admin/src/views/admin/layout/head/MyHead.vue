<template>
  <div class="flex gap-4 justify-between p-4">
    <div class="flex gap-4">
      <div>门店编号：{{ store.user.storeNo }}</div>
      <div>登录账号：{{ store.user.userName }}</div>
    </div>
    <div class="flex gap-2">
      <a-popover position="br" trigger="click">
        <a-button>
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
                {{ item.value.replace(/[\u4e00-\u9fa5]/g, "") }}
              </div>
            </li>
          </ul>

          <div>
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
          <!-- <a-card :body-style="{ padding: '0' }" class="w-[160px]" :bordered="false">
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
              <div v-auth>
                <a-divider />
                <a-menu-item>
                  <a :href="langFile" download="file.xlsx" target="_blank">
                    {{ t["翻译文件"] }}<icon-download />
                  </a>
                </a-menu-item>
                <a-menu-item @click="updateTranslationFile">
                  {{ t["更新翻译"] }}
                </a-menu-item>
              </div>
            </a-menu>
          </a-card> -->
        </template>
      </a-popover>

      <a-dropdown :popup-max-height="false" position="br">
        <a-button>
          <IconUser class="cursor-pointer" />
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
  const res = await updateFile(file, url);
};
onMounted(() => {
  setProfile();
});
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
