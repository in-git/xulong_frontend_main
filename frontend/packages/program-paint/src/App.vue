<template>
  <a-config-provider :locale="locale" size="mini">
    <RouterView />
    <!-- <template #empty>
        <div class="text-center w-100">
          NULL
        </div>
      </template> -->
  </a-config-provider>
</template>

<script setup lang="ts">
  import zhCN from '@arco-design/web-vue/es/locale/lang/zh-cn';
  import enUS from '@arco-design/web-vue/es/locale/lang/en-us';
  import th from '@arco-design/web-vue/es/locale/lang/th-th';
  import { computed } from 'vue';
  import { getLanguage } from './store/modules/system/system.utils';

  const lang = getLanguage().value;

  const locales: any = {
    zh: zhCN,
    en: enUS,
    lg_4: th,
  };
  const locale = computed(() => {
    return locales[lang.local] || zhCN;
  });
</script>
