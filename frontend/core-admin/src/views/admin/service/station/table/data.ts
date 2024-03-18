// eslint-disable-next-line import/prefer-default-export
export const stationColumns = [
  { title: "基站名称", dataIndex: "stationName" },
  { title: "状态", dataIndex: "status", slotName: "status" },
  { title: "店名", dataIndex: "storeName" },
  { title: "发送次数", dataIndex: "sendTimes" },
  // { title: "基站ID", dataIndex: "stationId" },
  { title: "创建时间", dataIndex: "createTime" },
  { title: "基站编码", dataIndex: "stationNum" },
  // { title: "基站IP", dataIndex: "stationIp" },
  { title: "版本", dataIndex: "fwVersion" },
  // { title: "MAC地址", dataIndex: "mac" },
  {
    title: "操作",
    dataIndex: "optional",
    slotName: "optional",
    fixed: "right",
    width: 180
  }
];
