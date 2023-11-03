<template>
  <div class="page-setting p-16">
    <a-form
      :model="form"
      size="mini"
      :wrapper-col-props="{
        span: 12,
      }"
      :label-col-props="{
        span: 6,
      }"
      @submit="submit"
    >
      <a-card :bordered="false">
        <template #title>
          <div class="text-bold">{{ t['基础设置'] }}</div>
        </template>
        <template #extra>
          <a-button size="mini" type="outline" html-type="submit">
            {{ tc['保存'] }}
          </a-button>
        </template>

        <a-form-item
          field="title"
          :label="t['网页标题']"
          :rules="[{ message: '2-16', minLength: 2, maxLength: 16 }]"
        >
          <a-input
            v-model="form.title"
            :max-length="16"
            show-word-limit
            :placeholder="t['请输入页面标题']"
          />
        </a-form-item>

        <a-form-item field="logo" label="LOGO">
          <a-image
            v-if="!!form.logo"
            :src="form.logo"
            :preview="false"
            :fit="'cover'"
            width="300"
            @click="upload"
          >
            <template #error>
              <a-button size="mini" @click="upload">
                {{ t['重新上传'] }}
                <IconUpload />
              </a-button>
            </template>
          </a-image>
          <a-button v-else size="mini" @click="upload">
            {{ tc['上传'] }}
            <IconUpload />
          </a-button>
        </a-form-item>
      </a-card>
    </a-form>
  </div>
</template>

<script setup lang="ts">
  import { updateDetails } from '@/api/service/store/store';
  import { updateFile } from '@/api/service/utils';
  import translate from '@/hook/useTranslate';
  import { useUploadFile } from '@/utils/file';
  import { getResult } from '@/utils/form';
  import { onMounted, onUnmounted, ref } from 'vue';
  import { pageSetting, showUserModal } from '../bus';

  const t = translate('用户管理');
  const tc = translate('公共模块');

  const form = ref({
    title: '',
    logo: '',
  });
  const submit = async (val: any) => {
    if (val.errors) {
      return;
    }
    const result = await updateDetails(form.value);
    getResult(result, null, null);
    document.title = form.value.title;
    showUserModal.value = false;
    pageSetting.value.title = form.value.title;
    pageSetting.value.logo = form.value.logo;
  };

  onMounted(async () => {
    const { logo, title } = pageSetting.value;
    form.value.logo = logo;
    form.value.title = title;
    window.onmousedown = (e) => {
      const target = e.target as HTMLElement;
      if (!target.closest('.user-setting')) {
        showUserModal.value = false;
      }
    };
  });
  onUnmounted(() => {
    window.onmousedown = null;
  });
  const upload = async () => {
    const file = await useUploadFile('image/*');
    const result = await updateFile(file);
    form.value.logo = result.data.data;
  };
</script>

<style lang="scss" scoped>
  .page-setting {
    background-color: #f8f8f8;
  }
</style>
