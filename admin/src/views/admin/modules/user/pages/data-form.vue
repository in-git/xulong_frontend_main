<template>
  <div>
    <a-page-header class="pt-0" @back="back" title="编辑信息"></a-page-header>
    <a-spin :spinning="table.loading" class="w-[100%]" v-if="userData">
      <a-form
        layout="vertical"
        @finish="submit"
        :rules="formRules"
        :model="userData.user"
        ref="formRef"
        :label-col="{ span: 4 }"
        :wrapper-col="{ span: 8 }"
      >
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-form-item :rules="{ required: true }" name="nickName" label="昵称">
            <a-input v-model:value="userData.user.nickName" />
          </a-form-item>

          <a-form-item :rules="{ required: true }" name="userName" label="用户名">
            <a-input v-model:value="userData.user.userName" />
          </a-form-item>

          <a-form-item name="telephone" label="手机号">
            <a-input-number class="w-[100%]" v-model:value="userData.user.telephone" />
          </a-form-item>

          <a-form-item name="password" label="密码">
            <a-input-password v-model:value="userData.user.password" />
          </a-form-item>

          <a-form-item label="角色">
            <a-select
              allow-clear
              :field-names="{ label: 'roleName', value: 'roleId' }"
              :options="userData.roles"
              v-model:value="userData.roleIds"
              mode="multiple"
            ></a-select>
          </a-form-item>

          <div class="flex gap-4">
            <a-button type="primary" htmlType="submit">保存</a-button>
            <a-button @click="reset">重置</a-button>
          </div>
        </a-card>
      </a-form>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import type { IResponse } from '@/api/config/types';
import { list } from '../data/curd';
import { allowEditMenu, table } from '../data/data';

import { formRef, userData, formRules } from '../data/form';
import { addUser, updateUser } from '@/api/modules/user/user';
import { notify } from '@/utils/common/common';

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = async () => {
  let result: IResponse | undefined = undefined;
  userData.value.user.roleIds = userData.value.roleIds;
  if (!userData.value.user.userId) {
    const { data } = await addUser(userData.value.user);
    result = data;
  } else {
    const { data } = await updateUser(userData.value.user);
    result = data;
  }
  notify(result);
  await list();
  back();
};
const reset = () => {
  formRef.value?.resetFields();
};
</script>

<style lang="scss" scoped></style>
