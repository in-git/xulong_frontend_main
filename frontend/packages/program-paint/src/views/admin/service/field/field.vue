<template>
  <div class="table-container">
    <a-card class="mb-12" :bordered="false">
      <div class="flex justify-between">
        <a-button type="primary" @click="addNew">
          {{ t['新增'] }}
        </a-button>
        <div class="flex">
          <div class="flex gc-4">
            <a-input-search
              v-model="query.fieldName"
              search-button
              :placeholder="t['请输入字段名']"
              :button-text="tc['搜索']"
              @search="search"
              @keydown.enter="search"
            ></a-input-search>
            <a-button status="warning" @click="resetQuery">
              <IconClose />
            </a-button>
          </div>
          <a-divider :direction="'vertical'" class="h-100"></a-divider>
          <InDelete :disabled="selectedKeys.length <= 0" @ok="delByIds" />
        </div>
      </div>
    </a-card>
    <a-card :bordered="false">
      <a-table
        v-bind="comTableConfig"
        v-model:selectedKeys="selectedKeys"
        :bordered="false"
        size="medium"
        :columns="watchColumn"
        :data="tableData"
        table-layout-fixed
        :row-selection="rowSelection"
        :scroll="{ y: '760px' }"
        page-position="bottom"
        row-key="fieldId"
        :pagination="{
          pageSize: query.pageSize,
          total: query.total,
          current: query.pageNum,
          showJumper: true,
          showPageSize: true,
          showTotal: true,
        }"
        @page-change="pageChange"
        @page-size-change="pageSizeChange"
      >
        <template #fieldName="{ record }">
          <!-- <span v-if="record.isDel === 'N'">
          {{ tm[record.fieldName] }}
        </span> -->
          <span>
            {{ record.fieldName }}
          </span>
        </template>
        <template #status="{ record }">
          <IconCheck
            v-if="record.status === '0'"
            style="color: green"
          ></IconCheck>
          <IconClose v-else style="color: red"></IconClose>
        </template>
        <template #optional="{ record }">
          <a-space>
            <a-button
              :disabled="record.isDel === 'N'"
              @click="editItem(record)"
            >
              {{ tc['编辑'] }}
            </a-button>
            <InDelete
              :disabled="record.isDel === 'N'"
              @ok="delByIds(record.fieldId)"
            >
              {{ tc['删除'] }}
            </InDelete>
          </a-space>
        </template>
      </a-table>
    </a-card>

    <a-modal
      v-model:visible="form.modal"
      :draggable="true"
      :title="tc['操作']"
      :footer="false"
      :mask-closable="false"
    >
      <a-form
        :model="form"
        :wrapper-col-props="{ span: 16 }"
        :label-col-props="{ span: 8 }"
        layout="vertical"
        size="large"
        @submit="submit"
      >
        <!-- <a-form-item
          field="fieldCode"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['字段名']"
        >
          <a-input
            allow-clear
            :max-length="250"
            v-model="form.fieldCode"
            show-word-limit
          />
        </a-form-item> -->
        <a-form-item
          field="fieldName"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['字段名']"
        >
          <a-input
            v-model="form.fieldName"
            allow-clear
            :max-length="100"
            show-word-limit
          />
        </a-form-item>

        <a-form-item
          field="status"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['使用状态']"
        >
          <a-radio-group v-model="form.status">
            <a-radio value="0">{{ t['是'] }}</a-radio>
            <a-radio value="1">{{ t['否'] }}</a-radio>
          </a-radio-group>
        </a-form-item>

        <a-form-item
          field="fieldType"
          :rules="{ required: true, message: tc['校验失败'] }"
          :label="t['类型']"
        >
          <a-radio-group v-model="form.fieldType" :options="filedOptions">
          </a-radio-group>
        </a-form-item>
        <a-form-item>
          <a-button type="primary" html-type="submit">
            {{ t['保存'] }}
          </a-button>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
  import useTableConfig from '@/hook/useTableConfig';
  import { onMounted, ref } from 'vue';
  import {
    addField,
    delField,
    listField,
    updateField,
  } from '@/api/service/field/field';
  import translate, { useTranslateTable } from '@/hook/useTranslate';
  import { Field } from '@/api/service/field/type';
  import { getResult } from '@/utils/form';
  import { form, resetForm } from './form';
  import { columns } from './columns';
  import InDelete from '../../components/InDelete.vue';

  const watchColumn = useTranslateTable('商品字段', columns);
  const t = translate('商品字段');
  const tc = translate('公共模块');
  const { rowSelection, selectedKeys, comTableConfig } =
    useTableConfig(columns);
  const tableData = ref([] as Array<Field>);

  const queryConfig = {
    orderByColumn: 'field_id',
    pageNum: 1,
    pageSize: 20,
    total: 0,
    isAsc: 'desc',
    status: '',
    fieldName: '',
  };
  const query = ref({
    ...queryConfig,
  });

  function getList() {
    listField(query.value).then((res) => {
      tableData.value = res.rows;
      query.value.total = res.total;
    });
  }
  onMounted(() => {
    getList();
  });
  function pageChange(index: number) {
    query.value.pageNum = index;
    getList();
  }

  async function delByIds(id: string) {
    let ids = [];
    if (id) {
      ids = [id];
    } else {
      ids = selectedKeys.value;
    }
    const result = await delField(ids);
    getResult(result, getList, form.value);
    selectedKeys.value = [];
  }
  const filedOptions = [
    {
      label: t.value['文本'],
      value: 0,
    },
    {
      label: t.value['数字'],
      value: 1,
    },
    // {
    //   label: t.value["图片"],
    //   value: 2,
    // },
  ];
  /**
   * 注释: 更改页数
   *
   * */
  const pageSizeChange = (size: number) => {
    query.value.pageSize = size;
    getList();
  };

  const addNew = () => {
    resetForm();
    form.value.status = '0';
    form.value.modal = true;
  };

  /**
   * 注释:保存
   *
   * */
  const submit = async (validate: any) => {
    if (!validate.errors) {
      if (!form.value.fieldId) {
        const res = await addField(form.value);
        getResult(res, getList, form.value);
      } else {
        const res = await updateField(form.value);
        getResult(res, getList, form.value);
      }
    }
  };
  /**
   * 注释:重置筛选
   *
   * */
  const resetQuery = () => {
    query.value = {
      ...queryConfig,
    };
    selectedKeys.value = [];
    getList();
  };
  const search = () => {
    query.value.pageNum = 1;
    getList();
  };
  /**
   * 注释: 编辑
   *
   * */
  const editItem = (item: Field) => {
    form.value = {
      ...item,
      modal: true,
      fieldType: Number(item.fieldType),
    };
  };
</script>
