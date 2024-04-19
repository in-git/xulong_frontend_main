<template>
  <div class="flex gc-24 align-center">
    <a-tooltip :content="t['批量更新']">
      <a-button shape="circle" @click="showBatchUpdate = true">
        <IconFile />
      </a-button>
    </a-tooltip>

    <!-- <a-button type="text" @click="showFontModal = true">{{ tc["字体"] }}</a-button> -->
    <a-button v-auth shape="circle" @click="visible = true"> <IconCheck /> </a-button>

    <a-dropdown position="bottom" trigger="click" :popup-max-height="300">
      <a-button shape="circle">
        <icon-translate :size="18" />
      </a-button>
      <template #content>
        <a-card
          style="width: 160px"
          :body-style="{ padding: '0' }"
          :bordered="false"
          title="选择语言"
        >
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
            <a-menu-item @click="showUserModal = true">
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
    <a-modal v-model:visible="visible" width="800px" title="操作">
      <AuditVue v-if="userInfo?.admin" />
    </a-modal>
    <BatchUpdate></BatchUpdate>
    <FontVue></FontVue>
    <UserSetting />
  </div>
</template>

<script setup lang="ts">
import { logoff, updateFile } from "@/api/service/utils";
import translate from "@/hook/useTranslate";
import { getLangList, setLang } from "@/i18n";
import { getUserInfo } from "@/store/modules/user/utils";
import { useUploadFile } from "@/utils/file";
import { Message } from "@arco-design/web-vue";
import { onMounted, ref } from "vue";
import AuditVue from "./audit/Audit.vue";
import BatchUpdate from "./batch-update/BatchUpdate.vue";
import FontVue from "./font/Font.vue";
import UserSetting from "./user-setting/UserSetting.vue";

import { showBatchUpdate } from "./batch-update/bus";
import { showUserModal } from "./user-setting/bus";

const userInfo = getUserInfo();
const data = [
  {
    label: "昵称",
    value: userInfo.nickName
  },
  {
    label: "门店编号",
    value: userInfo.storeNo
  }
];
const t = translate("系统主页");
const visible = ref(false);

/**
 * 注释:退出登录
 *
 * */
const langList = ref([] as Array<any>);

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

onMounted(async () => {
  langList.value = await getLangList();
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
