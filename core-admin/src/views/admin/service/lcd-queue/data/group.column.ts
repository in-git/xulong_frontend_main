const columns: any[] = [
  {
    title: "总计",
    dataIndex: "total",
    key: "total"
  },
  {
    title: "成功",
    dataIndex: "suc",
    key: "suc"
  },
  {
    title: "超时",
    dataIndex: "timeout",
    key: "timeout"
  },
  {
    title: "等待",
    dataIndex: "wait",
    key: "wait"
  },
  {
    title: "发送时间",
    dataIndex: "createTime",
    key: "createTime"
  },
  {
    title: "批次名称",
    dataIndex: "batchName",
    key: "batchName"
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
  }
];

export default { columns };
