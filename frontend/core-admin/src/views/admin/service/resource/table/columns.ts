import { TableColumnData } from "@arco-design/web-vue";

// eslint-disable-next-line import/prefer-default-export
export default [
  // { title: "index", dataIndex: "index", slotName: "index", width: 50 },
  { title: "商品名称", dataIndex: "goodsName" },
  { title: "商品图片", dataIndex: "goodsPhoto", width: 180 },
  { title: "店名", dataIndex: "storeName" },
  { title: "部门", dataIndex: "department" },
  { title: "视频", dataIndex: "video" },
  { title: "图片", dataIndex: "imageSrc" },
  { title: "SKU", dataIndex: "sku" },
  {
    title: "操作",
    dataIndex: "optional",
    slotName: "optional",
    fixed: "right",
    width: 300
  }
] as Array<TableColumnData>;
