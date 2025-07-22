<template>
  <div>
    <div class="header">
      <div class="go-home">
        <slot></slot>
      </div>
      <div class="flex items-center gap-4">
        <a-dropdown>
          <a-button>翻译</a-button>
          <template #overlay>
            <a-menu>
              <a-menu-item>下载翻译文件</a-menu-item>
              <a-menu-item>更新翻译文件</a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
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
import usePageStore from '@/store/page';

const pageStore = usePageStore();
const { t, locale } = useI18n();
const changeLang = () => {
  localStorage.setItem('lang', pageStore.$state.lang);
  locale.value = pageStore.$state.lang;
};

const download = () => {};
const update = () => {};
</script>

<style lang="scss" scoped>
.header {
  @apply flex justify-between p-6;
  .go-home {
    @apply cursor-pointer text-[2rem]  flex items-center gap-4;
  }
}
</style>
