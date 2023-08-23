import { ref } from 'vue';
export const templateColumns = [
  {
    title: "模板名称",
    dataIndex: "templateName",
  },
  {
    title: "操作",
    dataIndex: "optional",
    slotName:'optional'
  },
];
export const templateTable =ref()