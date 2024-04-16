<template>
  <div class="table-head">
    <a-card :bordered="false" :header-style="{ padding: '0 12px' }">
      <template #title> 固件升级 </template>

      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
      >
        <a-row :gutter="12">
          <a-col :span="6">
            <a-form-item field="value1" label="Value 1" label-col-flex="80px">
              <a-input v-model="form.value" allow-clear placeholder="please enter..." />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item field="value2" label="Value 2" label-col-flex="80px">
              <a-input v-model="form.value" allow-clear placeholder="please enter..." />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item field="value3" label="Value 3" label-col-flex="80px">
              <a-input v-model="form.value" allow-clear placeholder="please enter..." />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button>刷新</a-button>
              <a-button type="primary">查询</a-button>
            </div>
          </a-col>
        </a-row>
      </a-form>

      <div>
        <div class="flex gc-12">
          <a-button type="primary" @click="showForm = true">
            新建
            <template #icon>
              <IconPlus />
            </template>
          </a-button>
          <a-button>刷新</a-button>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { showForm } from "../../data/form";

const form = ref({
  value: ""
});
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
</style>
