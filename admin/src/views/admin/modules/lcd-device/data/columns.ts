import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    dataIndex: 'mediaId',
    title: '设备ID',
  },
  {
    dataIndex: 'status',
    title: '状态',
  },
  {
    dataIndex: 'storeName',
    title: '门店名称',
  },
  {
    dataIndex: 'goodsName',
    title: '商品名称',
  },
  {
    dataIndex: 'templateName',
    title: '模板名称',
  },
  {
    dataIndex: 'resolutionDesc',
    title: '分辨率',
  },

  {
    title: '控制',
    dataIndex: 'display',
  },
  {
    dataIndex: 'label',
    title: '分组',
    width: 200,
  },
  {
    title: '固件版本',
    dataIndex: 'fwVersion',
  },
  {
    dataIndex: 'operation',
    title: '操作',
    fixed: 'right',
    width: 180,
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
