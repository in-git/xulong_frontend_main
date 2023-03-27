import { TableHeader } from '@/views/paint/modules/components/table/types';

export const columns: Array<TableHeader> = [
    {
      title: "templateName",
      dataIndex: "templateName",
    },
    {
      title: "imgSrc",
      dataIndex: "imgSrc",
    },
    {
      title: "scale",
      dataIndex: "scale",
    },
    {
      title: "resolutionDesc",
      dataIndex: "resolutionDesc",
    },
    {
      title: "resolutionWidth",
      dataIndex: "resolutionWidth",
    },
    {
      title: "templateId",
      dataIndex: "templateId",
    },
    {
      title: "resolutionHeight",
      dataIndex: "resolutionHeight",
    },
  ];

  export const initColums=()=>{
    return columns.map(item=>{
        return {
            ...item,
            width: 200,
            ellipsis: true,
            tooltip: true,
            align: "center",
            dataIndex:item.title,
            slotName:item.title
        }
    })
  }