<template>
  <a-modal v-model:visible="showUserModal" :title="t['个人中心']" width="700px" :footer="false">
    <a-tabs>
      <a-tab-pane key="base" :title="t['基础配置']">
        <a-card> <BaseSetting /></a-card>
      </a-tab-pane>
      <a-tab-pane key="password" title="修改密码">
        <a-card> <Password /></a-card>
      </a-tab-pane>
      <a-tab-pane key="page" title="个性化">
        <a-card> <PageSetting /></a-card>
      </a-tab-pane>
    </a-tabs>
  </a-modal>
</template>

<script setup lang="ts">
import translate from "@/hook/useTranslate";
import BaseSetting from "./BaseSetting.vue";
import { showUserModal } from "./bus";
import PageSetting from "./PageSetting.vue";
import Password from "./Password.vue";

const t = translate("用户管理");
</script>

<style lang="scss" scoped>
:deep(.arco-card-body) {
  height: 400px;
}
</style>
