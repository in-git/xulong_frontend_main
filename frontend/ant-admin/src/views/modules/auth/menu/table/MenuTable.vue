<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="menuData"
      :columns="columns"
      :custom-row="customRow"
      :scroll="{ y: page.$state.pagination.height }"
      :loading="tableLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: menuQuery.pageSize,
        total: menuQuery.total,
        current: menuQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :row-selection="{
        selectedRowKeys: tableKeys,
        onChange,
      }"
      rowKey="menuId"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'optional'">
          <div class="flex gc-4 justify-center">
            <a-dropdown-button trigger="click" @click="editMenu(record as SystemMenu)">
              <a-button type="link">
                <EditOutlined />
              </a-button>
              <template #overlay>
                <a-menu style="height: fit-content">
                  <a-menu-item @click="del(record.menuId)">Delete Menu</a-menu-item>
                </a-menu>
              </template>
            </a-dropdown-button>
          </div>
        </template>
        <template v-if="column.key === 'menuType'">
          <a-tag>
            <span v-if="record.menuType === 'C'">Category</span>
            <span v-else-if="record.menuType === 'M'">Menu</span>
            <span v-else-if="record.menuType === 'F'">Button</span>
          </a-tag>
        </template>
        <template v-if="column.key === 'icon'">
          <component :is="getIcon(record.icon)"></component>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { delMenu } from '@/api/modules/auth/menu/menu';
import type { SystemMenu } from '@/api/modules/auth/menu/types';
import { getIcon } from '@/data/config/system';
import { tableKeys, tableLoading } from '@/data/table/config';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import type { EditOutlined } from '@ant-design/icons-vue';
import { Modal, message } from 'ant-design-vue';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import { editMenu, loadMenuData, menuColumns, menuData, menuQuery } from './data';
const page = pageStore();

const onChange = (keys: Key[]) => {
  tableKeys.value = keys;
};

const columns =
  findColumnByName('menu')?.selected ||
  menuColumns.filter(e => {
    e.align = 'center';
    e.ellipsis = true;
    e.key = `${e.dataIndex}`;
    return e.default;
  });
const del = async (id: string) => {
  console.log(id);
  Modal.confirm({
    title: 'Are you sure?',
    centered: true,
    async onOk() {
      const { data } = await delMenu(id);
      message.success(data.msg);
      loadMenuData();
    },
  });
};
const pageChange = (
  pagination: TablePaginationConfig,
  filters: Record<string, FilterValue>,
  sorter: SorterResult<any> | SorterResult<any>[],
) => {
  menuQuery.value.pageNum = pagination.current;
  menuQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    menuQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadMenuData();
};

onMounted(async () => {
  loadMenuData();
});

const customRow = (record: SystemMenu) => {
  return {
    onClick: () => {
      if (tableKeys.value.includes(record.menuId)) {
        tableKeys.value = tableKeys.value.filter(e => e !== record.menuId);
      } else {
        tableKeys.value.push(record.menuId);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};

defineExpose({
  loadMenuData,
});
</script>

<style lang="scss" scoped></style>
