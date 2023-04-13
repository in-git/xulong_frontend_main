import { ref } from "vue";
export const EDITOR_MODE = false;
export const ADDED_MODE = true;
export const columns = [
  { title: "基站ID", dataIndex: "stationId" },
  { title: "基站编码", dataIndex: "stationNum" },
  { title: "基站名称", dataIndex: "stationName" },
  { title: "基站IP", dataIndex: "stationIp" },
  { title: "MAC地址", dataIndex: "mac" },
  { title: "状态", dataIndex: "status" },
  { title: "范围标签", dataIndex: "rangeTag" },
  { title: "发送次数", dataIndex: "sendTimes" },
  { title: "创建时间", dataIndex: "createTime" },
  { title: "操作", dataIndex: "optional", slotName: "optional" },
];
/* 表单元素 */
export const form = ref<Station & { model: boolean; type: boolean }>({
  model: false,
  type: EDITOR_MODE,
  stationId: "",
  stationNum: "",
  stationName: "",
  stationIp: "",
  mac: "",
  status: "",
  deptId: "",
  rangeTag: 0,
  sendTimes: 0,
  createTime: "",
  retainSend: 0,
});
export const resetForm = () => {
  form.value = {
    model: false,
    type: EDITOR_MODE,
    stationId: "",
    stationNum: "",
    stationName: "",
    stationIp: "",
    mac: "",
    status: "",
    deptId: "",
    rangeTag: 0,
    sendTimes: 0,
    createTime: "",
    retainSend: 0,
  };
};
