import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  { dataIndex: 'recordId', title: '记录ID' },
  { dataIndex: 'goodsName', title: '商品名称' },
  { dataIndex: 'rawData', title: '变价前' },
  { dataIndex: 'postData', title: '变价后' },
  { dataIndex: 'createTime', title: '操作时间' },
  { dataIndex: 'username', title: '操作者' },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
