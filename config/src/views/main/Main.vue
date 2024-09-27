<template>
  <div>
    <a-layout class="h-screen">
      <Header></Header>
      <a-layout-content class="p-8 h-full">
        <a-row :gutter="12" class="h-full">
          <a-col :span="8" class="h-full">
            <History ref="historyRef" />
          </a-col>
          <a-col :span="16">
            <a-form :model="mainForm" @finish="submit" :disabled="loading">
              <a-card :title="t('Form')">
                <template #extra>
                  <a-button type="primary" htmlType="submit">{{ t('Submit') }}</a-button>
                </template>
                <a-form-item :label="t('Client')" name="clientTypeName" required>
                  <a-select
                    @change="setOptions"
                    v-model:value="mainForm.clientTypeName"
                    :options="configList"
                  ></a-select>
                </a-form-item>
                <a-form-item
                  :label="t('Upload file')"
                  v-if="mainForm.clientTypeName === 'Thailand'"
                  name="file"
                >
                  <a-upload
                    name="file"
                    list-type="picture-card"
                    :show-upload-list="false"
                    :action="baseUrl"
                    @change="finish"
                    accept=".xlsx,.xls"
                  >
                    <div>
                      <loading-outlined v-if="loading"></loading-outlined>
                      <plus-outlined v-else></plus-outlined>
                      <div class="ant-upload-text">{{ t('Upload') }}</div>
                    </div>
                  </a-upload>
                </a-form-item>
                <a-divider></a-divider>
                <User :key="mainForm.clientTypeName"></User>
              </a-card>
            </a-form>
          </a-col>
        </a-row>
      </a-layout-content>
    </a-layout>
    <Preview :data="mainForm" v-model:visible="resultModal"></Preview>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import '../init';
import { mainForm, resetMainForm } from './index';
import { getLocalConfig, configList } from '../init';
import User from './user/User.vue';
import { userList } from './user/data';
import { useCloned } from '@vueuse/core';
import { message } from 'ant-design-vue';
import History from './history/History.vue';
import Preview from './preview/Preview.vue';
import axios from 'axios';
import Header from './header/Header.vue';

const { t } = useI18n();
const historyRef = ref();
const resultModal = ref(false);
const loading = ref(false);

const baseUrl = ref(import.meta.env.VITE_BASEURL + '/uploadFile');
onMounted(async () => {
  await getLocalConfig();
});
const finish = (data: any) => {
  if (data?.file?.response) {
    const { data: path, code } = data.file.response;

    if (code == 200) {
      mainForm.value.file = path;
      message.success('Success');
    }
  }
};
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
      message.warn(t('Required user'));
      return;
    }
    loading.value = true;
    const { data } = await axios.post('/abutment', mainForm.value);
    resultModal.value = true;
    loading.value = false;
    historyRef.value?.getData();
    resetMainForm();
  } catch (error) {
    loading.value = false;
  }
};
</script>

<style lang="scss" scoped></style>
