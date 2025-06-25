<template>
  <div>
    <div class="header">
      <div class="go-home" @click="goHome">
        <HomeFilled />
        <span>{{ t(title) }}</span>
      </div>
      <div>
        <a-radio-group
          v-model:value="pageStore.$state.lang"
          :options="langOptions"
          @change="changeLang"
        ></a-radio-group>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import router from '@/router';
import usePageStore from '@/store/page/index';
import { HomeFilled } from '@ant-design/icons-vue';
const pageStore = usePageStore();

const goHome = () => router.push('/');
defineProps<{
  title: string;
}>();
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
.header {
  @apply flex justify-between p-6 bg-white;
  .go-home {
    @apply cursor-pointer text-[1.5rem] font-bold flex items-center gap-4;
  }
}
</style>
