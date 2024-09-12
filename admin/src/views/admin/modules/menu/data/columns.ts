import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: '菜单名称',
    dataIndex: 'menuName',
    width: 200,
  },
  {
    title: '排序',
    dataIndex: 'orderNum',
  },
  {
    title: '路径',
    dataIndex: 'path',
  },
  {
    title: '图标',
    dataIndex: 'icon',
  },
  {
    title: '组件路径',
    dataIndex: 'component',
  },
  {
    title: '是否为外部链接',
    dataIndex: 'isFrame',
  },
  {
    title: '菜单类型',
    dataIndex: 'menuType',
  },
  {
    title: '操作',
    dataIndex: 'operation',
    fixed: 'right',
    width: 200,
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
