import { TableColumnData } from '@arco-design/web-vue';

// eslint-disable-next-line import/prefer-default-export
export const columns: Array<TableColumnData> = [
  // { title: "字段代码", dataIndex: "fieldCode" },
  { title: '字段名', dataIndex: 'fieldName' },
  { title: '店名', dataIndex: 'storeName' },
  // { title: "类型", dataIndex: "type" },
  { title: '使用状态', dataIndex: 'status', slotName: 'status' },
  // { title: "备注", dataIndex: "remark" },
  // { title: "ID", dataIndex: "fieldId" },
  {
    title: '操作',
    dataIndex: 'optional',
    slotName: 'optional',
    fixed: 'right',
    width: 160,
  },
];
