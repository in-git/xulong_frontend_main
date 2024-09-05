import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: '设备ID',
    dataIndex: 'mediaId',
  },
  {
    title: '商品名称',
    dataIndex: 'goodsName',
  },

  {
    title: '状态',
    dataIndex: 'status',
  },
  {
    title: '触发类型',
    dataIndex: 'triggerType',
  },
  {
    title: '发送时间',
    dataIndex: 'sendTime',
  },
  {
    title: '完成时间',
    dataIndex: 'doneTime',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
