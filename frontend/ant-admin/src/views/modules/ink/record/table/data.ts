import type { IQuery } from '@/api/config/types';
import { listRecord } from '@/api/modules/ink/record/record';
import { tableLoading } from '@/data/table/config';
import type { DefaultColumn } from '@/types/management';
import type { Key } from 'ant-design-vue/es/table/interface';

export const recordColumns: DefaultColumn = [];

export const recordData = ref<any>();
export const recordKeys = ref<Key[]>([]);
export const loadRecordData = async () => {
  const { data } = await listRecord();
  console.log(data);

  recordData.value = data.rows;
  recordQuery.value.total = data.total;
  tableLoading.value = false;
};
export const recordQuery = ref<IQuery>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  //   orderByColumn: 'tag_code',
  pageSize: 20,
});
