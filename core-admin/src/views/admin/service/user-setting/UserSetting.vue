<template>
  <div class="template-container">
    <a-tabs>
      <a-tab-pane key="base" :title="t['基础配置']">
        <a-card class="h-full">
          <BaseSetting />
          <a-divider></a-divider>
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
import BaseSetting from "./BaseSetting.vue";
import PageSetting from "./PageSetting.vue";
import Password from "./Password.vue";

const t = translate("用户管理");
</script>

<style lang="scss" scoped></style>
