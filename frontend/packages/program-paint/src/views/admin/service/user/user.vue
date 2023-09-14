<template>
  <div>
    <div class="flex justify-between">
      <div class="flex gc-4">
        <a-button type="primary" @click="newItem">{{ t["新增"] }}</a-button>
      </div>
      <div class="flex gc-4">
        <a-button shape="circle" @click="getList">
          <IconRefresh />
        </a-button>
        <InDelete @ok="delByIds" :disabled="selectedKeys.length <= 0" />
      </div>
    </div>
    <a-divider></a-divider>
    <a-table
      v-bind="comTableConfig"
      page-position="bottom"
      :bordered="{ cell: true }"
      :columns="watchColumn"
      :data="tableData"
      :row-selection="rowSelection"
      v-model:selectedKeys="selectedKeys"
      @page-change="pageChange"
      row-key="userId"
      :pagination="{
        pageSize: tableConfig.pageSize,
        total: tableConfig.total,
        current: tableConfig.current,
        showJumper: true,
        showPageSize: true,
        showTotal: true,
      }"
    >
      <template #more="{ record }">
        <div class="flex justify-center gc-4">
          <a-button size="mini" shape="circle" @click="editUser(record)">
            <IconEdit></IconEdit>
          </a-button>
          <InDelete @ok="delByIds(record.userId)" size="mini" shape="circle">
            <IconDelete />
          </InDelete>
        </div>
      </template>
    </a-table>

    <a-modal
      v-model:visible="formModal.show"
      :title="tc['操作']"
      :footer="false"
      :mask-closable="false"
    >
      <a-form :model="formModal" @submit="save" :auto-label-width="true">
        <a-form-item
          :rules="{ required: true, message: tc['校验失败'] }"
          field="nickName"
          :label="t['昵称']"
        >
          <a-input v-model="formModal.nickName" />
        </a-form-item>
        <a-form-item
          :rules="{ required: true, message: tc['校验失败'] }"
          field="userName"
          :label="t['用户名']"
        >
          <a-input v-model="formModal.userName" />
        </a-form-item>
        <a-form-item
          :rules="{ required: true, message: tc['校验失败'] }"
          field="telephone"
          :label="t['手机号']"
        >
          <a-input v-model="formModal.telephone" />
        </a-form-item>
        <a-form-item
          :rules="{ required: true, message: tc['校验失败'] }"
          field="password"
          :label="t['密码']"
        >
          <a-input-password v-model="formModal.password" />
        </a-form-item>

        <a-form-item field="roleIds" :label="t['角色']">
          <a-select
            multiple
            v-model="formModal.roleIds"
            :options="roleOptions"
          ></a-select>
        </a-form-item>

        <a-form-item>
          <div class="flex w-100">
            <a-button size="small" type="primary" html-type="submit">{{
              t["保存"]
            }}</a-button>
          </div>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import useTableConfig from "@/hook/useTableConfig";
import { onMounted, ref } from "vue";
import InDelete from "../../components/InDelete.vue";
import columns from "./columns";
import translate, { useTranslateTable } from "@/hook/useTranslate";
import {
  addUser,
  listUser,
  delUser,
  updateUser,
  getUser,
} from "@/api/service/user/user";
import { IUser } from "@/api/service/user/types";
import { formModal, resetForm } from "./form";
import { getResult } from "@/utils/form";
import { listRole } from "@/api/service/user/roles";

const tc = translate("公共模块");
const watchColumn = useTranslateTable("用户管理", columns);
const t = translate("用户管理");
const tr = translate("角色管理");
const roleOptions = ref([] as Array<any>);

const { tableConfig, rowSelection, selectedKeys, comTableConfig } =
  useTableConfig(columns);

const tableData = ref([] as Array<IUser>);

function getList() {
  listUser({
    pageNum: tableConfig.value.current,
    pageSize: tableConfig.value.pageSize,
    orderByColumn: "create_time",
    isAsc: "desc",
  }).then((res) => {
    tableData.value = res.rows;
    tableConfig.value.total = res.total;
  });
}

onMounted(() => {
  getList();
});

function pageChange(index: number) {
  tableConfig.value.current = index;
  getList();
}

async function editUser(user: IUser) {
  const result = await getUser(user.userId as string);

  const data = result.data;
  formModal.value = {
    ...data.user,
  };
  roleOptions.value = data.roles.map((pres: any) => {
    return {
      label: tr.value[pres.roleName] || pres.roleName,
      value: pres.roleId,
      disabled: pres.disable,
    };
  });
  formModal.value.roleIds = [];
  formModal.value.show = true;
  data.roleIds.forEach((role: any) => {
    formModal.value.roleIds?.push(role);
  });
}

async function delByIds(id?: string) {
  let ids = [];
  if (id) {
    ids = [id];
  } else {
    ids = selectedKeys.value;
  }
  const result = await delUser(ids);
  getResult(result, getList, formModal.value);
  selectedKeys.value = [];
}

/**
 * 注释: 上传
 *
 * */
const save = async () => {
  let result = undefined;
  if (formModal.value.userId) {
    result = await updateUser(formModal.value);
  } else {
    result = await addUser(formModal.value);
  }
  getResult(result, getList, formModal.value);
};

const newItem = async () => {
  resetForm();
  formModal.value.show = true;
  roleOptions.value = (await listRole()).data.map((e: any) => {
    return {
      label: e.roleName,
      value: e.roleId,
    };
  });
};
</script>
