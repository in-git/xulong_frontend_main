import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  { dataIndex: 'recordId', title: '记录ID' },
  { dataIndex: 'goodsName', title: '商品名称' },
  { dataIndex: 'change', title: '查看变动' },
  { dataIndex: 'createTime', title: '操作时间' },
  { dataIndex: 'username', title: '操作者' },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
