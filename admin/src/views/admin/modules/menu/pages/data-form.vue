<template>
  <div>
    <a-page-header :on-back="back" title="编辑信息"></a-page-header>

    <a-form @finish="submit" :rules="formRules" :model="form" ref="formRef" :label-col="{ span: 4 }"
      :wrapper-col="{ span: 8 }">
      <a-form-item label="字段1">
        <a-input />
      </a-form-item>

      <a-row>
        <a-col :offset="4">
          <a-button type="primary" htmlType="submit" :loading="table.loading">保存</a-button>
          <a-button @click="reset">重置</a-button>
        </a-col>
      </a-row>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { allowEditMenu, table } from '../data/data'
import { formRef, form, formRules } from '../data/form'


const back = () => {
  allowEditMenu.value = false
}
const submit = () => {

}
const reset = () => {
  console.log()
  formRef.value?.resetFields()
}
</script>

<style lang="scss" scoped></style>
