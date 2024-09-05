<template>
  <div>
    <a-card title="菜单管理">
      <a-form :label-col="{ span: 2 }" label-align="left">
        <a-form-item label="搜索">
          <div class="flex gap-4">
            <div>
              <a-input placeholder="请输入"></a-input>
            </div>
            <a-button>搜索</a-button>
          </div>
        </a-form-item>
        <a-form-item label="选择范围">
          <a-radio-group></a-radio-group>
        </a-form-item>
      </a-form>
      <div class="flex justify-between">
        <a-button type="primary" @click="create">新建</a-button>
        <a-button danger type="link">
          批量删除
        </a-button>
      </div>
    </a-card>

    <XTable :columns="menuColumns" class="mt-4"></XTable>
  </div>
</template>

<script setup lang="ts">
import { menuColumns } from "../data/columns"
import { create } from "../data/curd"
import { query } from "../data/data"
</script>

<style lang="scss" scoped></style>
