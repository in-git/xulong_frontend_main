const columns: any[] = [
  {
    title: "批次名称",
    dataIndex: "batchName",
    key: "batchName"
  },
  {
    title: "总计",
    dataIndex: "total",
    key: "total"
  },
  {
    title: "超时|成功|等待",
    dataIndex: "data",
    key: "data"
  },
  {
    title: "发送时间",
    dataIndex: "createTime",
    key: "createTime"
  },

  // {
  //   title: "触发类型",
  //   dataIndex: "triggerType",
  //   key: "triggerType"
  // },
  {
    title: "触发描述",
    dataIndex: "triggerDesc",
    key: "triggerDesc"
  },
  {
    title: "",
    key: "operation",
    dataIndex: "operation",
    fixed: "right",
    width: 120
  }
];

export default { columns };
