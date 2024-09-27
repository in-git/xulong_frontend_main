<template>
  <div>
    <a-layout-header>
      <div class="flex justify-between">
        <div class="text-[1.5rem] font-bold">{{ t('Acquisition tool') }}</div>
        <div>
          <a-radio-group
            v-model:value="pageStore.$state.lang"
            :options="langOptions"
            @change="changeLang"
          ></a-radio-group>
        </div>
      </div>
    </a-layout-header>
  </div>
</template>

<script setup lang="ts">
import usePageStore from '@/store/page/index';
const pageStore = usePageStore();

const { t, locale } = useI18n();
const changeLang = () => {
  localStorage.setItem('lang', pageStore.$state.lang);
  locale.value = pageStore.$state.lang;
};
const langOptions = [
  {
    label: 'English',
    value: 'en',
  },
  {
    label: 'ภาษาไทย',
    value: 'th',
  },
  {
    label: '中文',
    value: 'zh',
  },
];
</script>

<style lang="scss" scoped>
.ant-layout-header {
  * {
    color: white;
  }
}
</style>
