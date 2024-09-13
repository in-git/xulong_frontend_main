<template>
  <div class="h-[100vh]">
    <a-layout>
      <a-layout-header>获价工具</a-layout-header>
      <a-layout-content class="pt-12">
        <a-form :model="mainForm" @finish="submit" :disabled="loading">
          <a-row>
            <a-col :span="12" :offset="6">
              <a-card title="表单填写">
                <template #extra>
                  <a-button type="primary" htmlType="submit">提交</a-button>
                </template>

                <a-form-item label="客户端" name="clientTypeName" required>
                  <a-radio-group
                    @change="setOptions"
                    v-model:value="mainForm.clientTypeName"
                    :options="configList"
                  ></a-radio-group>
                </a-form-item>
                <a-divider></a-divider>
                <User></User>
              </a-card>
            </a-col>
          </a-row>
        </a-form>
      </a-layout-content>
    </a-layout>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import '../init';
import { mainForm } from './index';
import { getLocalConfig, configList } from '../init';
import User from './user/User.vue';
import { userList } from './user/data';
import { useCloned } from '@vueuse/core';
import axios from 'axios';
import { message } from 'ant-design-vue';

const loading = ref(false);

onMounted(async () => {
  await getLocalConfig();
});
const setOptions = () => {
  configList.value.forEach(e => {
    if (e.value === mainForm.value.clientTypeName) {
      mainForm.value.excelColumn = e.data.excelColumn instanceof Array ? e.data.excelColumn : [];
      mainForm.value.refs = e.data.refs;
    }
  });
};
const submit = async () => {
  try {
    mainForm.value.users = useCloned(userList.value).cloned.value;
    if (mainForm.value.users.length === 0) {
      message.warn('必须填写用户');
      return;
    }
    loading.value = true;
    const { data } = await axios.post('/abutment', mainForm.value);
    message.success('成功添加，3秒后自动刷新');
    loading.value = false;
    setTimeout(() => {
      location.reload();
    }, 3000);
  } catch (error) {
    loading.value = false;
  }
};
</script>

<style lang="scss" scoped>
.ant-layout-header {
  color: white;
}
</style>
