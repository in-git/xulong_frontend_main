import type { TableColumnType } from 'ant-design-vue';

const menuColumns: TableColumnType[] = [
  {
    title: '菜单名称',
    key: 'menuName',
    dataIndex: 'menuName',
    width: 200,
  },
  {
    title: '排序',
    key: 'orderNum',
    dataIndex: 'orderNum',
  },
  {
    title: '路径',
    key: 'path',
    dataIndex: 'path',
  },
  {
    title: '图标',
    key: 'icon',
    dataIndex: 'icon',
  },
  {
    title: '组件路径',
    key: 'component',
    dataIndex: 'component',
  },
  {
    title: '是否为外部链接',
    key: 'isFrame',
    dataIndex: 'isFrame',
  },
  {
    title: '菜单类型',
    key: 'menuType',
    dataIndex: 'menuType',
  },
  {
    title: '操作',
    key: 'operation',
    dataIndex: 'operation',
    fixed: 'right',
    width: 200,
  },
];
const menuColumnsRef = ref(menuColumns);

export { menuColumns, menuColumnsRef };
