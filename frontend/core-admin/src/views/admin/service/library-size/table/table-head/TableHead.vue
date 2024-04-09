<template>
  <div class="table-head">
    <div class="container flex-1">
      <a-form
        :model="{}"
        :wrapper-col-props="{ span: 4 }"
        :label-col-props="{ span: 2 }"
        label-align="left"
      >
        <a-row :gutter="12" class="border-bottom">
          <a-col :span="6">
            <a-form-item field="value1" label="Value 1" label-col-flex="80px">
              <a-input v-model="form.value" placeholder="please enter..." />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item field="value2" label="Value 2" label-col-flex="80px">
              <a-input v-model="form.value" placeholder="please enter..." />
            </a-form-item>
          </a-col>
          <a-col :span="6">
            <a-form-item field="value3" label="Value 3" label-col-flex="80px">
              <a-input v-model="form.value" placeholder="please enter..." />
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

      <div class="my-24">
        <a-row>
          <a-col :span="6">
            <div class="flex gc-12">
              <a-button type="primary" @click="sizeCreate">
                新建
                <template #icon>
                  <IconPlus />
                </template>
              </a-button>
              <a-button @click="sizeList">刷新</a-button>
            </div>
          </a-col>
        </a-row>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { sizeCreate, sizeList } from "../../data/curd";

const form = ref({
  value: ""
});
</script>

<style lang="scss" scoped>
.table-head {
  ::v-deep(.arco-card-header) {
    border: none;
  }
  ::v-deep(.border-bottom) {
    border-bottom: 1px solid #ddd;
  }
}
</style>
