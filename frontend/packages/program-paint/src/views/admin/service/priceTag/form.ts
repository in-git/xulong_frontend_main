import { TableColumnData } from "@arco-design/web-vue";
import { ref } from "vue";
export const columns: Array<TableColumnData> = [
  {
    title: "价签图片",
    dataIndex: "imgSrc",
    slotName: "imgSrc",
    width: 120,
    tooltip: false,
  },
  { title: "基站名称", dataIndex: "stationName" },
  { title: "模板", dataIndex: "templateName", width: 160 },
  { title: "价签编码", dataIndex: "tagCode",width:220,slotName:"tagCode" },
  { title: "价签颜色", dataIndex: "tagColor" },
  { title: "绑定模式", dataIndex: "bindMode", slotName: "bindMode" },
  { title: "最近更新时间", dataIndex: "lastUpdateTime" },
  { title: "最后在线时间", dataIndex: "lastOnlineTime" },
  { title: "价签状态", dataIndex: "status" },
  { title: "信号强度", dataIndex: "rssi" },
  { title: "刷新次数", dataIndex: "refreshTimes" },
  { title: "电池电量", dataIndex: "soc" },
  { title: "摄氏温度", dataIndex: "centigrade" },
  { title: "剩余电量", dataIndex: "power" },
  { title: "速率", dataIndex: "rate" },
  { title: "固件版本", dataIndex: "fwVersion" },

  { title: "基站编码", dataIndex: "stationNum" },
  { title: "商品", dataIndex: "goodsName" },
  { title: "价签分辨率", dataIndex: "resolutionDesc" },
  { title: "分辨率宽度", dataIndex: "resolutionWidth" },
  { title: "分辨率高度", dataIndex: "resolutionHeight" },
  // { title: "价签分辨率", dataIndex: "tagResolution" },
  { title: "绑定时间", dataIndex: "bindingTime" },
  // { title: "商品ID", dataIndex: "goodsId" },
  // { title: "模板ID", dataIndex: "templateId" },
  // { title: "价签ID", dataIndex: "stationId" },
  { title: "价签ID", dataIndex: "tagId" },
  {
    title: "操作",
    dataIndex: "optional",
    slotName: "optional",
    fixed: "right",
  },
];
const formData = {
  modal: false,
  tagId: "",
  tagResolution: "",
  stationNum: "",
  remark: "",
  bindMode: "",
};
export const form = ref(formData);
export const resetForm = () => {
  form.value = formData;
};
