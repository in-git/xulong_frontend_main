export const columns = [
  {
    title: "菜单ID",
    key: "menuId",
    dataIndex: "menuId",
  },
  {
    title: "菜单名称",
    key: "menuName",
    dataIndex: "menuName",
  },
  {
    title: "排序号",
    key: "orderNum",
    dataIndex: "orderNum",
  },
  {
    title: "跳转路径",
    key: "path",
    dataIndex: "path",
  },
  {
    title: "组件路径",
    key: "component",
    dataIndex: "component",
  },
  {
    title: "是否为外部链接",
    key: "isFrame",
    dataIndex: "isFrame",
    //   render: (text) => (text === '1' ? '是' : '否'),
  },
  {
    title: "菜单类型",
    key: "menuType",
    dataIndex: "menuType",
    //   render: (text) => (text === 'M' ? '目录' : '菜单'),
  },
  {
    title: "是否显示",
    key: "visible",
    dataIndex: "visible",
    //   render: (text) => (text === '1' ? '是' : '否'),
  },
  {
    title: "图标",
    key: "icon",
    dataIndex: "icon",
  },
  {
    title: "创建时间",
    key: "createTime",
    dataIndex: "createTime",
  },
  {
    title: "操作",
    key: "actions",
    dataIndex: "actions",
    slotName: "actions",
  },
];
