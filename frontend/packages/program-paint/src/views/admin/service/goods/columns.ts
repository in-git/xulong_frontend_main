import { TableColumnData } from "@arco-design/web-vue/es/table/interface";

const colums: Array<TableColumnData> = [
  { title: "商品名称", dataIndex: "goodsName" },
  { title: "刷新次数", dataIndex: "refreshTimes" },
  { title: "条形码", dataIndex: "barCode" },
  { title: "销售单位", dataIndex: "salesUnit" },
  { title: "零售价", dataIndex: "retailPrice" },
  { title: "会员价", dataIndex: "memberPrice" },
  { title: "促销价格", dataIndex: "salePrice" },
  { title: "二维码链接", dataIndex: "qrcodeUrl" },
  { title: "商品图片", dataIndex: "goodsPhoto" },
  { title: "创建时间", dataIndex: "createTime" },
  { title: "扩展字段", dataIndex: "expands" },
  { title: "商品ID", dataIndex: "goodsId" },
  { title: "部门ID", dataIndex: "deptId" },
  {
    title: "操作",
    dataIndex: "optional",
    slotName: "optional",
    fixed: "right",
    width: 100,
  },
];

export default colums;
