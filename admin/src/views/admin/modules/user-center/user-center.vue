<template>
  <div>
    <a-tabs>
      <a-tab-pane key="info" tab="用户信息">
        <UserInfo />
      </a-tab-pane>
      <a-tab-pane key="base" tab="基础配置">
        <PageSetting />
      </a-tab-pane>
      <a-tab-pane key="password" tab="密码">
        <a-card>
          <a-form
            layout="vertical"
            :model="passwordForm"
            :wrapper-col="{
              span: 6,
            }"
          >
            <a-form-item label="旧密码" name="oldPassword">
              <a-input-password v-model:value="passwordForm.oldPassword" />
            </a-form-item>
            <a-form-item label="新密码" name="newPassword">
              <a-input-password v-model:value="passwordForm.oldPassword" />
            </a-form-item>
            <a-button type="primary">保存</a-button>
          </a-form>
        </a-card>
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import UserInfo from './info/UserInfo.vue';
import PageSetting from './page-setting/PageSetting.vue';

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
});
</script>

<style lang="scss" scoped></style>
