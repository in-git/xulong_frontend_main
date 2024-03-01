<template>
  <div>
    <a-table
      :bordered="page.table.bordered"
      :data-source="templateData"
      :columns="
        findColumnByName('template')?.selected ||
        templateColumns.filter(e => {
          e.align = 'center';
          e.key = `${e.dataIndex}`;
          e.ellipsis = true;
          return e.default;
        })
      "
      :scroll="{ y: page.$state.pagination.height }"
      :loading="templateLoading"
      :size="page.$state.table.size"
      :sticky="page.$state.table.sticky"
      @change="pageChange"
      :pagination="{
        pageSize: templateQuery.pageSize,
        total: templateQuery.total,
        current: templateQuery.pageNum,
        showLessItems: page.$state.pagination.showLessItems,
        showQuickJumper: page.$state.pagination.showQuickJumper,
        simple: page.$state.pagination.simple,
      }"
      :custom-row="customRow"
      :row-selection="{
        selectedRowKeys: templateKeys,
        onChange,
        fixed: true,
      }"
      rowKey="templateId"
    >
      <template #bodyCell="{ record, column }">
        <template v-if="column.key === 'imgSrc'">
          <a-image :fallback="failure" :src="record.imgSrc" :height="60"></a-image>
        </template>

        <template v-else-if="column.key === 'optional'">
          <a-dropdown-button
            trigger="click"
            @click.stop="selectMenu((record as Template).templateId)"
          >
            <div>Draw</div>
            <template #overlay>
              <a-menu>
                <a-menu-item
                  v-for="(item, key) in templateDropdown"
                  :key="key"
                  @click="item.action(record as Template)"
                  :style="{ color: !item.danger ? '' : 'red' }"
                >
                  {{ item.title }}
                  <template #icon>
                    <component :is="item.icon"></component>
                  </template>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown-button>
        </template>
        <template v-else-if="column.key === 'share'">
          <CheckOutlined v-if="record.share === '0'" style="color: var(--green)" />
          <CloseOutlined v-else style="color: var(--red)" />
        </template>
        <template v-else-if="column.key === 'major'">
          <a-tag v-if="record.share === '0'" class="text-bold" color="green">主</a-tag>
          <a-tag v-else class="text-999">副</a-tag>
        </template>
        <template v-else-if="column.key === 'templateId'">
          <a-typography-paragraph
            copyable
            ellipsis
            :content="record.templateId"
          ></a-typography-paragraph>
        </template>
        <template v-else-if="column.key === 'templateName'">
          <a-typography-paragraph
            copyable
            ellipsis
            :content="record.templateName"
          ></a-typography-paragraph>
        </template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import type { Field } from '@/api/modules/field/types';
import type { Template } from '@/api/modules/template/types';
import failure from '@/assets/failure.png';
import { findColumnByName } from '@/store/columns/utils';
import { pageStore } from '@/store/page/utils';
import { copyText } from '@/utils/common/utils';
import { CheckOutlined, CloseOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import type {
  FilterValue,
  Key,
  SorterResult,
  TablePaginationConfig,
} from 'ant-design-vue/es/table/interface';
import { openFieldForm } from '../../field/head/data';
import { templateForm } from '../form/data';
import {
  loadTemplateData,
  templateColumns,
  templateData,
  templateDropdown,
  templateKeys,
  templateLoading,
  templateQuery,
} from './data';
const page = pageStore();

const onChange = (keys: Key[]) => {
  templateKeys.value = keys;
};
const selectMenu = (id: string) => {
  templateKeys.value = [id];
};

const pageChange = (
  pagination: TablePaginationConfig,
  filters: Record<string, FilterValue>,
  sorter: SorterResult<Field> | SorterResult<Field>[],
) => {
  templateQuery.value.pageNum = pagination.current;
  templateQuery.value.pageSize = pagination.pageSize;
  if (sorter instanceof Array) {
    return;
  }
  if (sorter.columnKey) {
    templateQuery.value.orderByColumn = `${sorter.columnKey}`;
  }
  loadTemplateData();
};
onMounted(async () => {
  loadTemplateData();
});
const edit = (item: Template) => {
  templateForm.value = item;
  openFieldForm();
};

const customRow = (record: Template) => {
  return {
    onClick: () => {
      if (templateKeys.value.includes(record.templateId)) {
        templateKeys.value = templateKeys.value.filter(e => e !== record.templateId);
      } else {
        templateKeys.value.push(record.templateId);
      }
    },
    ondblclick() {
      /* Edit form */
    },
  };
};
const copyId = (id: string) => {
  copyText(id);
  message.success('Copied');
};
defineExpose({
  loadTemplateData,
});
onMounted(() => {
  loadTemplateData();
});
</script>

<style lang="scss" scoped></style>
