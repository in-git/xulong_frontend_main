import type { TableColumnType } from 'ant-design-vue';

const materialColumns: TableColumnType[] = [
  {
    title: '素材',
    dataIndex: 'url',
    align: 'center',
  },
  {
    title: '名称',
    dataIndex: 'name',
    align: 'center',
  },
  {
    title: '时间',
    dataIndex: 'second',
    align: 'center',
  },
  {
    title: '操作',
    dataIndex: 'operation',
    align: 'center',
  },
];
const columns: TableColumnType[] = [
  {
    title: '广告名称',
    dataIndex: 'name',
  },
  {
    title: '尺寸',
    dataIndex: 'publicizeSize',
  },
  // {
  //   title: "素材大小",
  //   dataIndex: "materialsBytes"
  // },
  {
    title: '类型',
    dataIndex: 'type',
  },

  {
    title: '操作',
    dataIndex: 'operation',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef, materialColumns };
