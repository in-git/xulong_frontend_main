import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  {
    title: "字典 ID",
    dataIndex: "dictId"
  },
  {
    title: "字典值",
    dataIndex: "dictValue"
  },
  {
    title: "字典名称",
    dataIndex: "dictName"
  },
  {
    title: "字典类型",
    dataIndex: "dictType"
  },
  {
    title: "字典排序",
    dataIndex: "dictSort"
  },
  {
    title: "操作",
    dataIndex: "operation"
  }
];

export default { columns };
