<template>
  <div>
    <div
      class="system__icon"
      v-if="pageStore.$state.theme === SYS_THEME.DARK"
      @click="setTheme(SYS_THEME.LIGHT)"
    >
      <XImage :preview="false" :src="moonPng" :width="20"></XImage>
    </div>
    <div class="system__icon" v-else @click="setTheme(SYS_THEME.DARK)">
      <XImage :preview="false" :src="sunPng" :width="20"></XImage>
    </div>
  </div>
</template>

<script setup lang="ts">
import moonPng from '@/assets/svg/moon.svg';
import sunPng from '@/assets/svg/sun.svg';
import usePageStore from '@/store/pages';
import { pageForm } from '../../modules/user-center/data';
import { updateDetails } from '@/api/modules/auth/store';
import { notify } from '@/utils/common/common';
import { SYS_THEME } from '@/enum/system';
import { useDark } from '@vueuse/core';
import { pageConfig } from '@/initial';

const pageStore = usePageStore();

const setTheme = async (theme: SYS_THEME) => {
  pageStore.$state.theme = theme;
  pageConfig.value.algorithm = theme;
  pageForm.value.theme = theme;
  const isDark = useDark();
  isDark.value = theme === SYS_THEME.DARK;
  const { data } = await updateDetails(pageForm.value);
  notify(data);
};
</script>

<style lang="scss" scoped></style>
