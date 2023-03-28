import { TableHeader } from '@/views/paint/modules/components/table/types';

export const columns: Array<TableHeader> = [
    {
      title: "模板名",
      dataIndex: "templateName",
    },
    {
      title: "预览图",
      dataIndex: "imgSrc",
    },
    {
      title: "缩放",
      dataIndex: "scale",
    },
    {
      title: "价签尺寸",
      dataIndex: "resolutionDesc",
    },
    {
      title: "宽",
      dataIndex: "resolutionWidth",
    },
    {
      title: "模板ID",
      dataIndex: "templateId",
    },
    {
      title: "高",
      dataIndex: "resolutionHeight",
    },
  ];

  export const initColums=()=>{
    return columns.map(item=>{
        return {
            fixed:true,
            ellipsis: true,
            tooltip: true,
            align: "center",
            width:100,
            slotName:item.dataIndex,
            ...item,
        }
    })
  }