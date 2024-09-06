<template>
  <div>
    <a-page-header class="pt-0" @back="back" title="编辑信息"></a-page-header>
    <a-spin :spinning="table.loading" class="w-[100%]">
      <a-form
        layout="vertical"
        @finish="submit"
        :rules="formRules"
        :model="form"
        ref="formRef"
        :label-col="{ span: 4 }"
        :wrapper-col="{ span: 8 }"
      >
        <a-card :bordered="false" :body-style="{ paddingTop: '0' }">
          <a-form-item field="roleKey" label="角色名称">
            <a-input v-model:value="form.roleName"></a-input>
          </a-form-item>
          <a-form-item field="remark" label="备注">
            <a-input v-model:value="form.remark"></a-input>
          </a-form-item>
          <a-form-item label="菜单分配">
            <a-card>
              <a-tree></a-tree>
            </a-card>
          </a-form-item>
          <div class="flex gap-4">
            <a-button type="primary" htmlType="submit">保存</a-button>
            <a-button @click="reset">重置</a-button>
          </div>
        </a-card>
      </a-form>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { list } from '../data/curd';
import { allowEditMenu, table } from '../data/data';
import { formRef, form, formRules } from '../data/form';

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = () => {
  if (form.value.id) {
    /* 添加 */
  } else {
    /* 修改 */
  }
  reset();
  list();
};
const reset = () => {
  formRef.value?.resetFields();
};
</script>

<style lang="scss" scoped></style>
