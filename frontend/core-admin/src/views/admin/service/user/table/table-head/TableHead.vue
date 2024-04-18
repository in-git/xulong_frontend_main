<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> 用户管理 </template>

      <a-form
        :model="userQuery"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
      >
        <a-row :gutter="12">
          <a-col :span="6">
            <a-form-item field="userName" label="用户名" label-col-flex="80px">
              <a-input v-model="userQuery.userName" allow-clear @keydown.enter="fetchListUser" />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item field="nickName" label="昵称" label-col-flex="80px">
              <a-input v-model="userQuery.nickName" allow-clear @keydown.enter="fetchListUser" />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item field="phonenumber" label="手机号" label-col-flex="80px">
              <a-input v-model="userQuery.phonenumber" allow-clear @keydown.enter="fetchListUser" />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="fetchListUser">查询</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>

      <div>
        <div class="flex gc-12">
          <a-button type="primary" @click="create">
            新建
            <template #icon>
              <IconPlus />
            </template>
          </a-button>
          <a-button @click="fetchListUser">刷新</a-button>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { create, fetchListUser } from "../../data/curd";
import { userQuery } from "../../data/table";
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
