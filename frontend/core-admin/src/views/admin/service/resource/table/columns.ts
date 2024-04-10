import { TableColumnData } from "@arco-design/web-vue";

// eslint-disable-next-line import/prefer-default-export
export default [
  // { title: "index", dataIndex: "index", slotName: "index", width: 50 },
  { title: "商品名称", dataIndex: "goodsName" },
  { title: "店名", dataIndex: "storeName" },
  { title: "部门", dataIndex: "department" },
  { title: "视频", dataIndex: "video", width: 300 },
  { title: "图片", dataIndex: "goodsPhoto", width: 300 },
  { title: "SKU", dataIndex: "sku" },
  {
    title: "操作",
    dataIndex: "optional",
    slotName: "optional",
    fixed: "right"
  }
] as Array<TableColumnData>;
