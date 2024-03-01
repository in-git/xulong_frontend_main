import type { IQuery } from '@/api/config/types';
import type { DefaultColumn } from '@/types/management';
import type { Key } from 'ant-design-vue/es/table/interface';

export const tableLoading = ref<boolean>(false);
export const tableColumns: DefaultColumn = [];

export const tableData = ref<any>();
export const tableKeys = ref<Key[]>([]);
export const loadTableData = () => {};
export const tableQuery = ref<IQuery>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  //   orderByColumn: 'tag_code',
  pageSize: 20,
});
