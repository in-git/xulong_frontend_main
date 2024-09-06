import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  { title: '商品名称', dataIndex: 'goodsName' },
  { title: '店名', dataIndex: 'storeName' },
  { title: '部门', dataIndex: 'department' },
  { title: '视频', dataIndex: 'video', width: 300 },
  { title: '图片', dataIndex: 'goodsPhoto', width: 300 },
  { title: 'SKU', dataIndex: 'sku' },
  {
    title: '操作',
    dataIndex: 'operation',
    slotName: 'operation',
    fixed: 'right',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
