<template>
  <div class="password-setting p-16 h-100">
    <a-form
      :model="form"
      size="mini"
      :wrapper-col-props="{
        span: 8,
      }"
      :label-col-props="{
        span: 6,
      }"
      @submit="submit"
    >
      <a-card :bordered="false">
        <template #title>
          <div class="text-bold">{{ t['密码配置'] }}</div>
        </template>
        <template #extra>
          <a-button size="mini" type="outline" html-type="submit">
            {{ tc['保存'] }}
          </a-button>
        </template>

        <a-form-item
          field="oldPassword"
          :label="t['旧密码']"
          :rules="[
            { message: '6-16', minLength: 6, maxLength: 16, required: true },
          ]"
        >
          <a-input-password v-model="form.oldPassword" />
        </a-form-item>

        <a-form-item
          field="newPassword"
          :label="t['新密码']"
          :rules="[
            { required: true, message: '6-16', minLength: 6, maxLength: 16 },
          ]"
        >
          <a-input-password v-model="form.newPassword" />
        </a-form-item>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
  import { updateUserPwd } from '@/api/service/user';
  import translate from '@/hook/useTranslate';
  import { getResult } from '@/utils/form';
  import { ref } from 'vue';
  import { showUserModal } from '../bus';

  const t = translate('用户管理');
  const tc = translate('公共模块');

  const form = ref({
    oldPassword: '',
    newPassword: '',
  });

  const submit = async (val: any) => {
    if (val.errors) {
      return;
    }
    const result = await updateUserPwd(
      form.value.oldPassword,
      form.value.newPassword
    );
    if (result.code === 200) {
      getResult(result, null, null);
      showUserModal.value = false;
    }
  };
</script>

<style lang="scss" scoped>
  .password-setting {
    background-color: #f8f8f8;
  }
</style>
