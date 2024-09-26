<template>
  <div>
    <a-form-item :title="t('User')">
      <div class="flex justify-between mb-4">
        <div>{{ t('User list') }}</div>
        <a-button type="link" @click="open">{{ t('Create') }}</a-button>
      </div>
      <div class="flex flex-col">
        <a-table :columns="comColumns" :data-source="userList">
          <template #bodyCell="{ record, column }">
            <template v-if="column.dataIndex === 'edit'">
              <div class="flex gap-4">
                <a-button @click="edit(record as any)">{{ t('Edit') }}</a-button>
                <a-button @click="remove(record.id)">{{ t('Delete') }}</a-button>
              </div>
            </template>
          </template>
        </a-table>
      </div>
    </a-form-item>
    <a-modal v-model:open="visible" :title="t('Create user')" centered :footer="false">
      <a-form layout="vertical" @finish="addUser" :model="userForm" ref="formRef">
        <a-form-item :label="t('User name')" name="username" required>
          <a-input v-model:value="userForm.username" />
        </a-form-item>
        <a-form-item :label="t('Password')" name="password" required>
          <a-input-password v-model:value="userForm.password" />
        </a-form-item>
        <a-form-item :label="t('Shop id')" name="shopid" required>
          <a-input v-model:value="userForm.shopid" />
        </a-form-item>
        <a-form-item :label="'Sync'" name="sync">
          <a-radio-group
            v-model:value="userForm.sync"
            disabled
            :options="translateOptions(syncList)"
          />
        </a-form-item>
        <a-button :loading="loading" type="primary" html-type="submit">{{ t('Confirm') }}</a-button>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { columns, userForm, formRef, userList, visible, resetForm } from './data';
import { syncList } from './options';
import { remove, edit } from './curd';
import { translateOptions } from '@/utils/common/bin';
import { verify } from '@/api/modules';
import { message } from 'ant-design-vue';
import { nanoid } from 'nanoid';
const loading = ref(false);

const { t } = useI18n();
const open = () => {
  resetForm();
  visible.value = true;
};

const addUser = async () => {
  try {
    loading.value = true;
    const {
      data: { code, data },
    } = await verify(userForm.value);
    if (code === 'error') {
      message.warn(data);
      loading.value = false;
      return;
    }
    if (!userForm.value.id) {
      userForm.value.id = nanoid();
      userList.value.push({
        ...userForm.value,
      });
    } else {
      userList.value = userList.value.map(item => {
        if (item.id === userForm.value.id) {
          item = {
            ...userForm.value,
          };
        }
        return item;
      });
    }
    loading.value = false;
    visible.value = false;
  } catch (error) {
    loading.value = false;
  }
};

const comColumns = computed(() => {
  return columns.map(e => {
    return {
      ...e,
      title: t(e.title as any),
    };
  });
});
</script>

<style lang="scss" scoped></style>
