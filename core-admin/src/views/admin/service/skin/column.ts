import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  {
    title: "皮肤名称",
    dataIndex: "skinName",
    width: 150
  },
  // {
  //   title: "分类",
  //   dataIndex: "category",
  //   width: 120
  // },

  // {
  //   title: "优先级",
  //   dataIndex: "priority",
  //   width: 100,
  //   sortable: {
  //     sortDirections: ["ascend", "descend"]
  //   }
  // },
  // {
  //   title: "功能标识",
  //   dataIndex: "func",
  //   width: 150
  // },
  {
    title: "主题名称",
    dataIndex: "theme",
    width: 150
  },
  // {
  //   title: "分组ID",
  //   dataIndex: "groupsId",
  //   width: 180
  // },
  // {
  //   title: "皮肤列表",
  //   dataIndex: "skinList",
  //   width: 200,
  //   render: ({ record }) => {
  //     return record?.length ? `${record.length}项` : "空";
  //   }
  // }
  {
    title: "预览",
    dataIndex: "preview",
    width: 120
  },
  {
    title: "操作",
    dataIndex: "operation",
    width: 150
  }
];

export default { columns };
