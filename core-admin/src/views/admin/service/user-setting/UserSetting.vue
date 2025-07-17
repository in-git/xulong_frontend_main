<template>
  <div class="template-container">
    <a-tabs>
      <a-tab-pane key="base" :title="t['基础配置']">
        <a-card class="h-full">
          <BaseSetting class="mb-4" />
          <PageSetting />
        </a-card>
      </a-tab-pane>
      <a-tab-pane key="password" :title="t['密码配置']">
        <Password />
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import BaseSetting from "./components/BaseSetting.vue";
import PageSetting from "./components/PageSetting.vue";
import Password from "./components/Password.vue";

const t = translate("用户管理");
</script>

<style lang="scss" scoped></style>
