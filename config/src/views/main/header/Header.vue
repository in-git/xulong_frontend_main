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

const { t } = useI18n();
const changeLang = () => {};
const langOptions = [
  {
    label: '中文',
    value: 'zh',
  },
  {
    label: 'English',
    value: 'en',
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
