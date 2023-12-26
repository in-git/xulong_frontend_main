<template>
  <div>
    <a-card :bordered="false" class="mb-12">
      <div class="flex justify-between">
        <div class="flex gc-4">
          <a-button type="primary" @click="newItem">{{ tc['新增'] }}</a-button>
        </div>
        <div>
          <InDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
        </div>
      </div>
    </a-card>

    <a-card :bordered="false">
      <a-table
        v-bind="comTableConfig"
        v-model:selectedKeys="selectedKeys"
        :loading="loading"
        :bordered="false"
        size="medium"
        page-position="bottom"
        :columns="watchColumn"
        :data="tableData"
        :row-selection="rowSelection"
        column-resizable
        row-key="id"
        :pagination="{
          pageSize: query.pageSize,
          total: query.total,
          current: query.pageNum,
          showJumper: true,
          showPageSize: true,
          showTotal: true,
        }"
        @page-change="pageChange"
        @pageSizeChange="pageSizeChange"
      >
        <template #imgSrc="{ record }">
          <a-image
            :preview="false"
            :src="record.imgSrc"
            width="100"
            height="45"
          ></a-image>
        </template>
        <template #bindMode="{ record }">
          <a-switch v-model:model-value="record.bindMode"></a-switch>
        </template>
        <template #actions="{ record }">
          <div class="flex justify-center gc-4">
            <a-link @click="edititem(record)">
            <IconEdit/>  {{ tc['编辑'] }}
            </a-link>
            <InDelete @ok="delByIds(record.id)"> {{ tc['删除'] }}</InDelete>
          </div>
        </template>
      </a-table>
    </a-card>

    <a-modal
      v-model:visible="showModal"
      :draggable="true"
      :title="tc['操作']"
      :footer="false"
      :mask-closable="false"
      width="600px"
    >
      <a-form
        layout="vertical"
        size="medium"
        :model="form"
        auto-label-width
        @submit-success="handleSubmit"
      >
        <a-form-item
          field="storeName"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['门店名称']"
        >
          <a-input v-model="form.storeName" />
        </a-form-item>
        <a-form-item
          field="storeManager"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['门店管理者']"
        >
          <a-input v-model="form.storeManager" />
        </a-form-item>
        <a-form-item
          field="telephone"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['联系电话']"
        >
          <a-input v-model="form.telephone" />
        </a-form-item>
        <a-form-item
          field="username"
          :rules="{ message: tc['校验失败'], minLength: 2, maxLength: 16 }"
          :label="t['用户名']"
        >
          <a-input v-model="form.username" />
        </a-form-item>
        <a-form-item
          field="password"
          :rules="{ message: tc['校验失败'], minLength: 6, maxLength: 16 }"
          :label="t['密码']"
        >
          <a-input-password v-model="form.password" />
        </a-form-item>
        <a-form-item>
          <a-button type="outline" html-type="submit">
            {{ tc['确定'] }}
          </a-button>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import useTableConfig from '@/hook/useTableConfig';
  import { onMounted, ref } from 'vue';
  import { Tag } from '@/api/service/priceTag/types';
  import {
    listStore,
    delStore,
    updateStore,
    addStore,
  } from '@/api/service/store/store';
  import translate, { useTranslateTable } from '@/hook/useTranslate';
  import { getResult, resetForm } from '@/utils/form';
  import { IQueryParams } from '@/interface/http/IAxios';
  import { form, showModal } from './form';
  import columns from './data';
  import InDelete from '../../components/InDelete.vue';

  const t = translate('门店管理');

  const { rowSelection, selectedKeys, comTableConfig } =
    useTableConfig(columns);
  const tableData = ref([] as Array<Tag>);

  const loading = ref(true);
  const tc = translate('公共模块');
  const watchColumn = useTranslateTable('门店管理', columns);
  const query = ref<IQueryParams>({
    pageNum: 1,
    pageSize: 10,
    total: 0,
    isAsc: 'desc',
    orderByColumn: 'create_time',
  });

  function getList() {
    loading.value=true
    listStore({
      pageNum: query.value.pageNum,
      pageSize: query.value.pageSize,
    }).then((res) => {
      tableData.value = res.rows;
      query.value.total = res.total;
      loading.value=false
    });
  }
  onMounted(() => {
    getList();
  });
  function pageChange(index: number) {
    query.value.pageNum = index;
    getList();
  }

  const newItem = () => {
    resetForm(form.value);
    showModal.value = true;
  };

  const edititem = (item: any) => {
    form.value = { ...item };
    showModal.value = true;
    form.value.username = item.user.userName;
    form.value.userId = item.user.userId;
  };
  async function delByIds(id: string) {
    let ids = [];
    if (id) {
      ids = [id];
    } else {
      ids = selectedKeys.value;
    }
    const result = await delStore(ids);
    getResult(result, getList, form.value);
    selectedKeys.value = [];
  }
  const pageSizeChange = (size: number) => {
    query.value.pageSize = size;
    getList();
  };
  /**
   * 注释: 提交
   *
   * */
  const handleSubmit = async (val: any) => {
    if (val.errors) {
      return;
    }
    let result = null;
    if (form.value.id) {
      result = await updateStore(form.value);
    } else {
      result = await addStore(form.value);
    }
    getResult(result, getList, form.value);
    showModal.value = false;
  };
</script>

<style lang="scss" scoped></style>
