<template>
  <div class="base-setting p-16">
    <a-form
      :model="form"

      :wrapper-col-props="{
        span: 8,
      }"
      :label-col-props="{
        span: 6,
      }"
      @submit="submit"
    >
      <a-card :bordered="false" class="mb-12">
        <template #title>
          <div class="text-bold">{{ t['个人配置'] }}</div>
        </template>
        <template #extra>
          <a-button  type="outline" html-type="submit">
            {{ tc['保存'] }}
          </a-button>
        </template>
        <a-form-item
          field="nickName"
          label="id"
          :rules="[{ required: true, message: '' }]"
        >
          <a-input disabled v-model="userinfo.deptId" />
        </a-form-item>
        <a-form-item
          field="nickName"
          :label="t['昵称']"
          :rules="[{ required: true, message: '' }]"
        >
          <a-input v-model="form.nickName" />
        </a-form-item>

        <a-form-item
          field="nickName"
          :label="t['头像']"
          :rules="[{ required: true, message: '' }]"
        >
          <a-avatar :image-url="userinfo.avatar" @click="upload"></a-avatar>
        </a-form-item>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
  import {
    getUserProfile,
    updateUserProfile,
    uploadAvatar,
  } from '@/api/service/user';
  import translate from '@/hook/useTranslate';
  import { getUserInfo } from '@/store/modules/user/utils';
  import { useUploadFile } from '@/utils/file';
  import { getResult } from '@/utils/form';
  import { computed, ref } from 'vue';
  import { showUserModal } from '../bus';

  const t = translate('用户管理');
  const tc = translate('公共模块');

  const userinfo = computed(() => {
    return getUserInfo();
  });
  const form = ref({
    userName: '',
    oldPassword: '',
    nickName: '',
    newPassword: '',
    userId: '',
  });
  /* Get userinfo */
  getUserProfile().then((res) => {
    const { data } = res;
    form.value.userName = data.user.userName;
    form.value.nickName = data.user.nickName;
    form.value.userId = data.user.userId;
  });

  const upload = async () => {
    const file = await useUploadFile('image/*');
    const result = await uploadAvatar(file);
    const info = getUserInfo();
    info.avatar = result.data;
  };
  const submit = async (val: any) => {
    if (val.errors) {
      return;
    }
    const result = await updateUserProfile(form.value);

    if (result.code === 200) {
      getResult(result, null, null);
      showUserModal.value = false;
    }
  };
</script>

<style lang="scss" scoped>
  .base-setting {
    background-color: #f8f8f8;
    height: 100%;
  }
</style>
