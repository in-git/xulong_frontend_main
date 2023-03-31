import { TableColumnData } from '@arco-design/web-vue';

export const columns:Array<TableColumnData>=[
    { title: '字段ID', dataIndex: 'fieldId' },
    { title: '字段编码', dataIndex: 'fieldCode' },
    { title: '字段名称', dataIndex: 'fieldName' },
    { title: '状态', dataIndex: 'status' },
    { title: '是否删除', dataIndex: 'isDel' },
    { title: '备注', dataIndex: 'remark' },
  ]