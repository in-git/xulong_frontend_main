<template>
  <a-card :body-style="{ padding: '1rem' }" class="layout-props relative">
    <!-- 分隔线 -->
    <a-tabs :active-key="mode" @tab-click="change">
      <a-tab-pane key="1" :tab="t('模板属性')">
        <StageConfig />
      </a-tab-pane>
      <a-tab-pane key="2" :tab="t('属性配置')">
        <PropsConfig />
      </a-tab-pane>
    </a-tabs>
  </a-card>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import StageConfig from '../modules/props/StageConfig.vue';
import PropsConfig from '../modules/props/PropsConfig.vue';
import { propMode } from '../data/stage';

const mode = ref('1');
const { t } = useI18n();

const change = (index: any) => {
  mode.value = index;
};

watch(
  propMode,
  () => {
    mode.value = propMode.value ? '1' : '2';
  },
  {
    deep: true,
    immediate: true,
  },
);
</script>

<style lang="scss" scoped>
.layout-props {
  width: 400px;
  min-width: 400px;
}
</style>
