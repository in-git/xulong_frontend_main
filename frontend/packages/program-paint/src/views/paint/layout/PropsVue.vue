<template>
  <div class="layout-props relative h-100">
    <!-- 分隔线 -->
    <a-tabs class="h-100" :active-key="mode" @tab-click="change">
      <a-tab-pane key="1" :title="t['模板属性']" style="height: 100%">
        <StageConfig />
      </a-tab-pane>
      <a-tab-pane key="2" :title="t['属性配置']"> <PropsConfig /> </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
  import StageConfig from '@/views/paint/modules/props/StageConfig.vue';
  import PropsConfig from '@/views/paint/modules/props/PropsConfig.vue';
  import translate from '@/hook/useTranslate';
  import { ref, watch } from 'vue';
  import { propMode } from '@/data/bus/stage';

  const t = translate('模板模块');
  const mode = ref('1');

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
    }
  );
</script>

<style lang="scss" scoped>
  .layout-props {
    color: var(--color-text-1);
    background: var(--color-bg-3);
    min-width: 300px;
  }
</style>
