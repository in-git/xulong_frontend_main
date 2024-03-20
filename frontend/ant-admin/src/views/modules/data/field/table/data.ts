import type { IQuery } from '@/api/config/types';
import { listField } from '@/api/modules/data/field/field';
import type { Field } from '@/api/modules/data/field/types';
import { tableLoading } from '@/data/table/config';
import type { DefaultColumn } from '@/types/management';
import { useCloned } from '@vueuse/core';
import type { Key } from 'ant-design-vue/es/vc-table/interface';
import { fieldForm } from '../form/data';
import { openFieldForm } from '../head/data';

export const filedColumns: DefaultColumn = [
  { title: '字段名', dataIndex: 'fieldName', key: 'fieldName', default: true },
  { title: '店名', dataIndex: 'storeName', key: 'storeName', default: true },
  { title: '使用状态', dataIndex: 'status', key: 'status', default: true },
  { title: '类型', dataIndex: 'fieldType', key: 'fieldType', default: true },
  {
    title: '操作',
    dataIndex: 'optional',
    key: 'optional',
    fixed: 'right',
    width: 160,
    default: true,
  },
];

const queryObj: IQuery & {
  fieldName: string;
} = {
  pageNum: 1,
  total: 0,
  isAsc: 'asc',
  pageSize: 20,
  fieldName: '',
};

export const fieldQuery = ref<IQuery>(queryObj);
export const filedKeys = ref<Key[]>([]);

export const optionalList = [];
export const resetFieldQuery = () => {
  fieldQuery.value = {
    ...queryObj,
  };
};

export const fieldData = ref<Field[]>();

export const editFieldForm = (item: Field) => {
  fieldForm.value = useCloned(item).cloned.value;
  openFieldForm();
};
export const loadFieldData = async () => {
  console.log('load');

  tableLoading.value = true;
  const { data } = await listField(fieldQuery.value);
  fieldData.value = data.rows;
  tableLoading.value = false;
  fieldQuery.value.total = data.total;
};
