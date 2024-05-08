<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="productData"
      :columns="columns"
      :custom-row="customRow"
      :scroll="{ y: page.$state.pagination.height }"
      :loading="tableLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: productQuery.pageSize,
        total: productQuery.total,
        current: productQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: productKeys,
        onChange,
      }"
      rowKey="goodsId"
    >
      <template #bodyCell="{ record, column }">
        <template v-if="column.key === 'imgSrc'">
          <a-image :src="record.imgSrc"></a-image>
        </template>
        <template v-else-if="column.key === 'optional'">
          <a-dropdown-button trigger="click" @click="editProductForm(record as Product)">
            <div>Edit</div>
            <template #overlay>
              <Contextmenu :menu-list="dropdownList" :record="record" />
            </template>
          </a-dropdown-button>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import type { Product } from '@/api/modules/data/product/types';
import { tableLoading } from '@/data/table/config';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import Contextmenu from '@/views/components/contextmenu/Contextmenu.vue';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import { productColumns } from './columns';
import {
  dropdownList,
  editProductForm,
  loadProductData,
  productData,
  productKeys,
  productQuery,
} from './data';

const page = pageStore();

const onChange = (keys: Key[]) => {
  productKeys.value = keys;
};

const columns =
  findColumnByName('product')?.selected ||
  productColumns.filter(e => {
    e.align = 'center';
    e.ellipsis = true;
    e.key = `${e.dataIndex}`;
    return e.default;
  });

const pageChange = (
  pagination: TablePaginationConfig,
  filters: Record<string, FilterValue>,
  sorter: SorterResult<Product> | SorterResult<Product>[],
) => {
  productQuery.value.pageNum = pagination.current;
  productQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    productQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadProductData();
};
onMounted(async () => {
  loadProductData();
});

const customRow = (record: any) => {
  return {
    onClick: () => {
      if (productKeys.value.includes(record.id)) {
        productKeys.value = productKeys.value.filter(e => e !== record.id);
      } else {
        productKeys.value.push(record.id);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};

defineExpose({
  loadProductData,
});
</script>

<style lang="scss" scoped></style>
