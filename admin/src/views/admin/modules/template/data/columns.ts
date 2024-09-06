import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: 'id',
    dataIndex: 'templateId',
  },
  {
    title: '模板名称',
    dataIndex: 'templateName',
  },
  {
    title: '预览图',
    dataIndex: 'imgSrc',
  },
  {
    title: '店名',
    dataIndex: 'storeName',
  },
  {
    title: '主/副',
    dataIndex: 'major',
  },
  {
    title: '是否共享',
    dataIndex: 'share',
  },
  {
    title: '价签尺寸',
    dataIndex: 'resolutionDesc',
  },

  {
    title: '操作',
    dataIndex: 'operation',
    width: 240,
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
