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

const baseUrl = `http://192.168.0.139:8080/api/abutment`;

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
    loading.value = true;
    mainForm.value.users = useCloned(userList.value).cloned.value;
    const { data } = await axios.post(baseUrl, mainForm.value);
    message.success(data.msg);
    loading.value = false;
    location.reload();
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
