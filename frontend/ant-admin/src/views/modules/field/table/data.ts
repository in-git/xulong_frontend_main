import type { IQuery } from '@/api/config/types';
import { listField } from '@/api/modules/field/field';
import type { Field } from '@/api/modules/field/types';
import type { TableColumnType } from 'ant-design-vue';
import type { Key } from 'ant-design-vue/es/vc-table/interface';

export const filedColumns: Array<
  TableColumnType & {
    /* Default field */
    default?: boolean;
  }
> = [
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
export const fieldLoading = ref(false);
export const filedKeys = ref<Key[]>([]);

export const optionalList = [];
export const resetFieldQuery = () => {
  fieldQuery.value = {
    ...queryObj,
  };
};

export const fieldData = ref<Field[]>();

export const loadFieldData = async () => {
  fieldLoading.value = true;
  const { data } = await listField(fieldQuery.value);
  fieldData.value = data.rows;
  fieldLoading.value = false;
  fieldQuery.value.total = data.total;
};
