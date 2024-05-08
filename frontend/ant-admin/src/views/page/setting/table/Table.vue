<template>
  <div class="table p-4">
    <h3 class="p-4 mb-8 text-bold">Table setting</h3>
    <a-space class="w-100" direction="vertical">
      <a-card>
        <a-flex justify="space-between" :align="'center'">
          <div>Table border</div>
          <a-switch v-model:checked="page.$state.table.bordered"></a-switch>
        </a-flex>
      </a-card>

      <Size title="Table size" v-model="page.$state.table.size" @change="setSize"></Size>

      <a-card>
        <a-flex justify="space-between" :align="'center'">
          <div>开启吸附</div>
          <a-switch v-model:checked="page.$state.table.sticky"></a-switch>
        </a-flex>
      </a-card>
      <a-divider class="my-8"></a-divider>
      <h3 class="p-4 mb-8 text-bold">分页配置</h3>

      <a-card>
        <a-flex justify="space-between" :align="'center'">
          <div>每页大小</div>
          <a-auto-complete
            v-model:value.number="page.$state.pagination.pageSize"
            style="width: 200px"
            :options="pageSizeOptions()"
            placeholder="input number"
          />
        </a-flex>
      </a-card>

      <a-card>
        <a-flex justify="space-between" :align="'center'">
          <div>简单分页</div>
          <a-switch v-model:checked="page.$state.pagination.simple"></a-switch>
        </a-flex>
      </a-card>

      <a-card>
        <a-flex justify="space-between" :align="'center'">
          <div>显示较少页面内容</div>
          <a-switch v-model:checked="page.$state.pagination.showLessItems"></a-switch>
        </a-flex>
      </a-card>

      <a-card>
        <div>Table height</div>
        <a-slider
          v-model:value="page.$state.pagination.height"
          :step="10"
          :max="1200"
          :min="400"
        ></a-slider>
      </a-card>
    </a-space>
  </div>
</template>

<script setup lang="ts">
import type { TableSize } from '@/store/page/types';
import { pageStore } from '@/store/page/utils';
import Size from '../../components/size/Size.vue';

const page = pageStore();

const setSize = (value: TableSize) => {
  page.$state.table.size = value;
};

const pageSizeOptions = () =>
  [10, 20, 30, 40, 50].map(e => {
    return {
      label: e,
      value: e,
    };
  });
</script>

<style lang="scss" scoped>
.table {
  height: 100%;
  background: #f5f5f5;
  width: 100%;
  overflow-y: auto;
}
</style>
