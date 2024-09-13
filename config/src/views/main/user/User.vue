<template>
  <div>
    <a-form-item title="配置用户">
      <div class="flex justify-between mb-4">
        <div>用户列表</div>
        <a-button type="link" @click="open">添加</a-button>
      </div>
      <div class="flex flex-col">
        <a-table :columns="columns" :data-source="userList">
          <template #bodyCell="{ record, column }">
            <template v-if="column.dataIndex === 'edit'">
              <div class="flex gap-4">
                <a-button @click="edit(record as any)">编辑</a-button>
                <a-button @click="remove(record.id)">删除</a-button>
              </div>
            </template>
          </template>
        </a-table>
      </div>
    </a-form-item>
    <a-modal v-model:open="visible" title="添加用户" centered :footer="false">
      <a-form layout="vertical" @finish="addUser" :model="userForm" ref="formRef">
        <a-form-item label="用户名" name="username" required>
          <a-input v-model:value="userForm.username" />
        </a-form-item>
        <a-form-item label="密码" name="password" required>
          <a-input v-model:value="userForm.password" />
        </a-form-item>
        <a-form-item label="店铺ID" name="shopid" required>
          <a-input v-model:value="userForm.shopid" />
        </a-form-item>
        <a-form-item label="同步" name="sync">
          <a-radio-group v-model:value="userForm.sync" disabled :options="syncList" />
        </a-form-item>
        <a-button type="primary" html-type="submit">确定</a-button>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { columns, userForm, formRef, userList, visible, resetForm } from './data';
import { syncList } from './options';
import { remove, edit } from './curd';
import { nanoid } from 'nanoid';

const open = () => {
  resetForm();
  visible.value = true;
};
const addUser = () => {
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
  resetForm();

  visible.value = false;
};
</script>

<style lang="scss" scoped></style>
