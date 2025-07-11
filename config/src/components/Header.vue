<template>
  <div>
    <div class="header">
      <div class="go-home">
        <slot></slot>
      </div>
      <div>
        <div>
          <a-radio-group
            v-model:value="pageStore.$state.lang"
            :options="langOptions"
            @change="changeLang"
          ></a-radio-group>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { langOptions } from '@/data/options';
import router from '@/router';
import usePageStore from '@/store/page';

const pageStore = usePageStore();
const { t, locale } = useI18n();
const changeLang = () => {
  localStorage.setItem('lang', pageStore.$state.lang);
  locale.value = pageStore.$state.lang;
  console.log(pageStore.$state.lang);
};

const goHome = () => router.push('/');
</script>

<style lang="scss" scoped>
.header {
  @apply flex justify-between p-6;
  .go-home {
    @apply cursor-pointer text-[2rem]  flex items-center gap-4;
  }
}
</style>
