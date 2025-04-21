const columns: any[] = [
  {
    title: '菜单名称',
    dataIndex: 'menuName',
    width: 200,
    show: true,
  },
  {
    title: '排序',
    dataIndex: 'orderNum',
    show: true,
  },
  {
    title: '路径',
    dataIndex: 'path',
    show: true,
  },
  {
    title: '图标',
    dataIndex: 'icon',
  },
  {
    title: '组件路径',
    dataIndex: 'component',
    show: true,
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
