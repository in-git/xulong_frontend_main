<template>
  <div class="profile p-12">
    <a-tabs v-model:activeKey="activeKey">
      <a-tab-pane key="userInfo" tab="User Info">
        <div class="p-8">
          <div class="banner flex flex-c">
            <div>
              Is Admin:
              <a-tag color="green" v-if="userModel.admin">
                <CheckOutlined style="color: green" />
              </a-tag>
              <a-tag color="pink" v-else>
                <CloseOutlined style="color: pink" />
              </a-tag>
            </div>
            <a-avatar
              class="avatar"
              src="https://imagedelivery.net/NuIlS-icgS-GBz54pfagaw/da0075ab-6211-4184-29c2-52996df7c600/width=1024,height=1024,fit=cover"
              :size="48"
            ></a-avatar>
          </div>
          <a-form
            :model="userModel"
            :labelCol="{ span: 4 }"
            :wrapperCol="{ span: 12 }"
            @finish="updateUserProfile"
          >
            <a-flex vertical>
              <a-form-item label="Account" v-if="userInfo" required>
                <a-input disabled v-model:value="userInfo.user.userName"></a-input>
              </a-form-item>
              <a-form-item label="Nickname" name="nickName" required>
                <a-input v-model:value="userModel.nickName"></a-input>
              </a-form-item>
              <a-form-item label="Email" name="email" required>
                <a-input v-model:value="userModel.email"></a-input>
              </a-form-item>
              <a-form-item label="Tel" name="telephone" required>
                <a-input v-model:value="userModel.telephone"></a-input>
              </a-form-item>
              <a-form-item label="Ip" name="loginIp">
                <a-input v-model:value="userModel.loginIp" disabled></a-input>
              </a-form-item>
              <a-form-item label="Save">
                <a-button type="primary" htmlType="submit">Save</a-button>
              </a-form-item>
            </a-flex>
          </a-form>
        </div>
      </a-tab-pane>
      <a-tab-pane key="2" tab="Security" force-render>
        <a-form
          :model="security"
          :labelCol="{ span: 6 }"
          :wrapperCol="{ span: 12 }"
          @finish="updatePwd"
        >
          <h2>
            <LockFilled />
            Security
          </h2>
          <a-divider></a-divider>
          <a-form-item name="oldPassword" label="Old password" required>
            <a-input
              v-model:value="security.oldPassword"
              placeholder="Please input old password"
            ></a-input>
          </a-form-item>
          <a-form-item name="newPassword" label="New password" required>
            <a-input
              v-model:value="security.newPassword"
              placeholder="Please input new password"
            ></a-input>
          </a-form-item>
          <a-form-item name="confirm" label="Confirm" required>
            <a-input
              v-model:value="security.newPassword"
              placeholder="Please input new password again"
            ></a-input>
          </a-form-item>
          <a-form-item label="Submit">
            <a-button html-type="submit" type="primary">Save</a-button>
          </a-form-item>
        </a-form>
      </a-tab-pane>
      <a-tab-pane key="3" tab="Web">
        <a-flex vertical :gap="12">
          <a-card>
            <a-flex justify="space-between" align="center">
              <div>Web title</div>
              <div class="flex align-center gc-8">
                <a-input placeholder="Web title"></a-input>
                <a-button type="primary">Submit</a-button>
              </div>
            </a-flex>
          </a-card>
          <a-card title="Web Logo">
            <div class="upload flex flex-s flex-col">
              <div class="text-center">
                <div class="plus flex flex-s text-32">
                  <PlusOutlined />
                </div>
                <div class="text-999 mt-12">web logo</div>
              </div>
            </div>
          </a-card>
        </a-flex>
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import { updatePassword, updateProfile } from '@/api/modules/user/user';
import { CheckOutlined, LockFilled, PlusOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import { security, userInfo, userModel } from './user';

const activeKey = ref('userInfo');

onMounted(() => {
  if (userInfo.value) {
    userModel.value = userInfo.value.user;
  }
});
const updatePwd = async () => {
  const { data } = await updatePassword(security.value.newPassword, security.value.oldPassword);
  message.success(data.msg);
};
const updateUserProfile = async () => {
  const { data } = await updateProfile(userModel.value);
  if (data.code === 200) {
    message.success(data.msg);
  }
};
</script>

<style lang="scss" scoped>
@import './profile';
</style>
