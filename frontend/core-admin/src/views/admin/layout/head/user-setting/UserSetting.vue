<template>
  <a-modal v-model:visible="showUserModal" :title="t['个人中心']" width="700px" :footer="false">
    <a-tabs>
      <a-tab-pane key="base" title="基础配置">
        <a-card :body-style="{ height: '350px' }"> <BaseSetting /></a-card>
      </a-tab-pane>
      <a-tab-pane key="password" title="基础配置">
        <a-card :body-style="{ height: '350px' }"> <Password /></a-card>
      </a-tab-pane>
      <a-tab-pane key="page" title="页面配置">
        <a-card :body-style="{ height: '350px' }"> <PageSetting /></a-card>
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
$hh: 32px;
.user-setting {
  width: 700px;
  position: fixed;
  height: 500px;
  left: calc(50% - 350px);
  top: calc(50% - 250px);
  background-color: white;
  box-shadow: 0 0 25px #808080b4;
  border-radius: 8px;
  z-index: 1000;
  padding: 0 12px;
}
</style>
./bus
