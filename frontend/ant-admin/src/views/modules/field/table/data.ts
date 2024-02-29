import type { IQuery } from '@/api/config/types';
import type { TableColumnType } from 'ant-design-vue';

export const filedColumns: Array<
  TableColumnType & {
    /* Default field */
    default?: boolean;
  }
> = [
  { title: '字段名', dataIndex: 'fieldName', key: 'fieldName', default: true },
  { title: '店名', dataIndex: 'storeName', key: 'storeName', default: true },
  { title: '使用状态', dataIndex: 'status', key: 'status', default: true },
  {
    title: '操作',
    dataIndex: 'optional',
    key: 'optional',
    fixed: 'right',
    width: 160,
    default: true,
  },
];
export const filedQuery = ref<IQuery>({
  pageNum: 1,
  total: 0,
  isAsc: 'asc',
  pageSize: 20,
});
