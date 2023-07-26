import { Tag } from "@/api/service/priceTag/types";
import translate from "@/hook/useTranslate";
import { TableColumnData } from "@arco-design/web-vue";
import { TransferItem } from "@arco-design/web-vue/es/transfer/interface";
import { computed, ref } from "vue";
const t = translate("价签管理");
export const columns: Array<TableColumnData> = [
  { title: "index", dataIndex: "index", width: 60, slotName: "index" },
  {
    title: "价签图片",
    dataIndex: "imgSrc",
    slotName: "imgSrc",
    width: 120,
    tooltip: false,
  },
  {
    title: "价签编码",
    dataIndex: "tagCode",
    width: 240,
    slotName: "tagCode",
  },
  {
    title: "是否更新",
    dataIndex: "upgrade",
    width: 120,
    slotName: "upgrade",
  },
  {
    title: "摄氏温度",
    dataIndex: "centigrade",
    slotName: "centigrade",
    width: 120,
  },
  { title: "店名", dataIndex: "storeName" },
  {
    title: "价签状态",
    dataIndex: "status",
    width: 100,
    filterable: {
      filters: [
        {
          text: t.value["在线"],
          value: "0",
        },
        {
          text: t.value["离线"],
          value: "1",
        },
      ],
      filter: null as any,
    },
  },
  {
    title: "价签尺寸",
    dataIndex: "resolutionDesc",
    filterable: {
      filters: [],
      filter: (value, record) => {
        return record.resolutionDesc === value;
      },
      multiple: false,
      triggerProps: {
        showArrow: true,
      },
    },
    width: 120,
  },
  {
    title: "信号",
    dataIndex: "rssi",
    width: 100,
    sortable: {
      sortDirections: ["ascend", "descend"],
      sorter: true,
    },
  },
  {
    title: "刷新次数",
    dataIndex: "refreshTimes",
    sortable: {
      sortDirections: ["ascend", "descend"],
      sorter: true,
    },
    width: 120,
  },
  {
    title: "剩余电量",
    dataIndex: "soc",
    width: 120,
    // sortable: {
    //   sortDirections: ["ascend", "descend"],
    //   sorter: true,
    // },
  },


  { title: "绑定时间", dataIndex: "bindingTime" },
  { title: "价签颜色", dataIndex: "tagColor" },
  { title: "绑定模式", dataIndex: "bindMode", slotName: "bindMode" },
  { title: "价签ID", dataIndex: "tagId" },
  { title: "固件版本", dataIndex: "fwVersion" },
  // { title: "剩余电量", dataIndex: "power" },
  // { title: "基站名称", dataIndex: "stationName" },
  // { title: "最后在线时间", dataIndex: "lastOnlineTime" },
  // { title: "商品ID", dataIndex: "goodsId" },
  // { title: "模板ID", dataIndex: "templateId" },
  // { title: "价签ID", dataIndex: "stationId" },
  // { title: "价签尺寸", dataIndex: "resolutionId" },
  { title: "商品", dataIndex: "goodsName" },
  // { title: "分辨率宽度", dataIndex: "resolutionWidth" },
  // { title: "分辨率高度", dataIndex: "resolutionHeight" },
  // { title: "基站编码", dataIndex: "stationNum" },
  // { title: "模板", dataIndex: "templateName", width: 160 },
  // { title: "速率", dataIndex: "rate" },
  // { title: "最近更新时间", dataIndex: "lastUpdateTime" },
  {
    title: "操作",
    dataIndex: "optional",
    slotName: "optional",
    fixed: "right",
    width: 180,
    align: "center",
  },
];
const formData: Tag & { modal: boolean } = {
  modal: false,
  tagId: "",
  tagCode: "",
  goodsId: "",
  templateId: "",
  mac: null,
  resolutionId: "",
  stationId: "",
  tagColor: "",
  bindMode: "0",
  bindingTime: "",
  lastUpdateTime: "",
  lastOnlineTime: "",
  status: "",
  rssi: 0,
  refreshTimes: 0,
  imgSrc: "",
  soc: 0,
  centigrade: 0,
  power: 0,
  rate: 0,
  fwVersion: "",
  type: "",
  deptId: "",
  stationName: "",
  stationNum: "",
  goodsName: "",
  templateName: "",
  resolutionDesc: "",
  resolutionWidth: 0,
  resolutionHeight: 0,
  vlast: 0,
};
export const form = ref(formData);
export const resetForm = () => {
  form.value = formData;
};
export const downloadArray = [
  {
    text: t.value["批量新增价签"],
    type: 0,
  },
  {
    text: t.value["批量绑定模板"],
    type: 1,
  },
];
export const uploadArray = [
  {
    text: t.value["批量新增"],
    type: 0,
  },
  {
    text: t.value["批量绑定"],
    type: 1,
  },
];
export const transferColumns = computed((): TransferItem[] => {
  return columns.map((e: any) => {
    return {
      label: t.value[e.title],
      value: e.dataIndex,
      disabled: false,
    };
  });
});
