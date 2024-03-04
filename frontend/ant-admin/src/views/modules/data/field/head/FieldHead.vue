<template>
  <div>
    <TableHead
      title="Field List"
      @create="create"
      v-bind="$attrs"
      @reset="reset"
      @search="loadFieldData"
      v-model:keyword="fieldQuery.fieldName"
      placeholder="Please input field name"
      @clear="reset"
    >
      <a-popconfirm
        placement="bottom"
        title="Are you sure to do this?"
        ok-text="Yes"
        cancel-text="No"
        @confirm="confirm"
        :disabled="filedKeys.length === 0"
      >
        <a-button :disabled="filedKeys.length === 0" danger>Delete Selected</a-button>
      </a-popconfirm>
    </TableHead>
  </div>
</template>

<script setup lang="ts">
import { delField } from '@/api/modules/data/field/field';
import TableHead from '@/views/components/table-head/TableHead.vue';
import { message } from 'ant-design-vue';
import { resetFieldForm } from '../form/data';
import { fieldQuery, filedKeys, loadFieldData, resetFieldQuery } from '../table/data';
import { openFieldForm } from './data';

const create = () => {
  resetFieldForm();
  openFieldForm();
};
const reset = () => {
  resetFieldQuery();
  loadFieldData();
};
const confirm = async () => {
  const { data } = await delField(filedKeys.value.map(e => `${e}`));
  if (data.code === 200) {
    message.success(data.msg);
  } else {
    message.warn(data.msg);
  }
  loadFieldData();
};
</script>

<style lang="scss" scoped></style>
@/api/modules/data/field/field
