<template>
  <div class="login-form">
    <div class="title">Login In</div>
    <div class="form">
      <a-form
        :model="accountForm"
        autocomplete="off"
        @finish="onFinish"
        size="large"
        layout="vertical"
      >
        <a-form-item
          label="Username"
          name="username"
          :rules="[{ required: true, message: 'Please input your username!' }]"
        >
          <a-input
            v-model:value="accountForm.username"
            placeholder="Please input your username"
            allowClear
          />
        </a-form-item>

        <a-form-item
          label="Password"
          name="password"
          :rules="[{ required: true, message: 'Please input your password!' }]"
        >
          <a-input-password
            v-model:value="accountForm.password"
            placeholder="Please input your password"
            allowClear
          />
        </a-form-item>

        <a-form-item :wrapper-col="{ offset: 0, span: 24 }">
          <div class="mb-12">
            Remember me
            <a-checkbox v-model:checked="accountForm.remember"></a-checkbox>
          </div>
          <a-divider></a-divider>
          <div class="flex justify-between">
            <div class="flex gc-4">
              <div>Select language</div>
              <div>
                <a-select
                  style="width: 120px"
                  v-model:value="accountForm.lang"
                  :options="langOptions"
                  size="small"
                ></a-select>
              </div>
            </div>
            <div class="flex gc-4">
              <a-dropdown trigger="click">
                <a class="ant-dropdown-link" @click.prevent>
                  <HistoryOutlined />
                  History
                  <DownOutlined />
                </a>
                <template #overlay>
                  <a-menu v-if="history.accountHistory.length > 0">
                    <a-menu-item
                      v-for="item in history.accountHistory"
                      :key="item.username"
                      @click="selectAccount(item)"
                    >
                      <div class="flex justify-between">
                        <span>{{ item.username }}</span>
                      </div>
                    </a-menu-item>
                  </a-menu>
                  <a-empty v-else></a-empty>
                </template>
              </a-dropdown>
            </div>
          </div>
        </a-form-item>

        <a-form-item :wrapper-col="{ offset: 0, span: 24 }">
          <a-button :loading="loading" type="primary" html-type="submit" block>Submit</a-button>
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { login } from '@/api/modules/auth/user/user';
import { langOptions } from '@/data/options/lang';
import type { Account } from '@/store/user/types';
import { getToken, loginHistory, rememberAccount, setToken } from '@/store/user/utils';
import { getUserProfile } from '@/views/layout/header/user-center/user';
import { useCloned } from '@vueuse/core';
import { message } from 'ant-design-vue';
import { accountForm } from './login';

const router = useRouter();
const history = loginHistory();
const loading = ref(false);

/* If you pass form  verification */
const onFinish = async () => {
  loading.value = true;
  if (accountForm.value.remember) {
    history.remember.password = accountForm.value.password;
    history.remember.username = accountForm.value.username;
  }
  try {
    const { data } = await login(accountForm.value);
    loading.value = false;

    if (data.data) {
      setToken(data.data.token);
    }
    /* Store the password locally */
    rememberAccount(useCloned(accountForm.value).cloned.value);
    await getUserProfile();
    router.push({
      name: 'layout',
    });

    message.success('Success');
  } catch (error: any) {
    loading.value = false;
  }
};
/* 
  When you first enter the page, Vue will load the password and account.
 */
onMounted(() => {
  if (history.remember.username && history.remember.password) {
    accountForm.value.password = history.remember.password;
    accountForm.value.username = history.remember.username;
  }
  if (getToken()) {
    router.push({
      name: 'layout',
    });
  }
});
const selectAccount = (account: Account) => {
  accountForm.value.password = account.password;
  accountForm.value.username = account.username;
};
</script>

<style lang="scss" scoped>
@import './index.scss';
</style>
