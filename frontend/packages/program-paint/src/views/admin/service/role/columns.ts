// eslint-disable-next-line import/prefer-default-export
export const columns = [
  {
    key: 'roleName',
    title: '角色名称',
    dataIndex: 'roleName',
  },
  {
    key: 'roleKey',
    title: '权限字符',
    dataIndex: 'roleKey',
  },
  // {
  //   key: "roleSort",
  //   title: "排序",
  //   dataIndex: "roleSort",
  // },

  // {
  //   key: "status",
  //   title: "状态",
  //   dataIndex: "status",
  // },
  // {
  //   key: "remark",
  //   title: "备注",
  //   dataIndex: "remark",
  // },
  // {
  //   key: "roleId",
  //   title: "ID",
  //   dataIndex: "roleId",
  // },
  {
    key: 'actions',
    title: '操作',
    dataIndex: 'actions',
    slotName: 'actions',
  },
  //   {
  //     key: "dataScope",
  //     title: "数据范围",
  //     dataIndex: "dataScope",
  //   },
  // {
  //   key: "menuCheckStrictly",
  //   title: "菜单选择权限",
  //   dataIndex: "menuCheckStrictly",
  // },
];
