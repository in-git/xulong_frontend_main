<template>
  <div>
    <a-popover trigger="click">
      <div class="system__icon">
        <GlobalOutlined />
        <DownOutlined class="text-[10px] ml-2" />
      </div>
      <template #content>
        <div class="drop-down w-[160px]">
          <a-menu>
            <a-menu-item v-for="item in langList" :key="item.key" @click="setLanguage(item.key)">
              {{ item.value }}
            </a-menu-item>
            <div v-admin>
              <a-menu-divider />
              <a-menu-item @click="updateTranslationFile">{{ t('更新翻译') }}</a-menu-item>
            </div>
          </a-menu>
        </div>
      </template>
    </a-popover>
  </div>
</template>

<script setup lang="ts">
import { updateLang } from '@/api/modules/user/user';
import { uploadFile } from '@/api/modules/utils/files';
import { LOCALSTORAGE_ENUM } from '@/enum/system';
import { initI18n, langList } from '@/i18n';
import { useUploadFile } from '@/utils/file/file';
import { message } from 'ant-design-vue';
import localforage from 'localforage';

const setLanguage = async (lang: string) => {
  await localforage.setItem(LOCALSTORAGE_ENUM.LANG, lang);
  await updateLang(lang);
  await initI18n();
  location.reload();
};
const { t } = useI18n();
const updateTranslationFile = async () => {
  const file = await useUploadFile('.xls,.xlsx');
  const { data } = await uploadFile({
    file: file,
    url: '/v2/sys/api/language',
  });
  message.info(data.msg);
};
</script>

<style lang="scss" scoped>
.drop-down {
  .ant-menu {
    border: none !important;
  }
}
</style>
