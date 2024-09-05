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
          <a-form-item label="菜单名称" name="menuName">
            <a-input allow-clear v-model:value="form.menuName" />
          </a-form-item>
          <a-form-item label="组件路径" name="component">
            <a-input allow-clear v-model:value="form.component" />
          </a-form-item>
          <a-form-item label="是否为链接" name="isFrame">
            <a-radio-group :options="isOptions" allow-clear v-model:value="form.isFrame" />
          </a-form-item>
          <a-form-item label="排序" name="orderNum">
            <a-input-number :min="0" v-model="form.orderNum" class="w-[100%]"></a-input-number>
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
import { isOptions } from '@/data/system.options';
import { list } from '../data/curd';
import { allowEditMenu, table } from '../data/data';
import { formRef, form, formRules } from '../data/form';

const back = () => {
  allowEditMenu.value = false;
  reset();
};
const submit = () => {
  if (form.value.menuId) {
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
