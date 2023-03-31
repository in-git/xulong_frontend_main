import { TableColumnData } from '@arco-design/web-vue';

export const columns:Array<TableColumnData> = [

    {
        title: "标签代码",
        dataIndex: "tagCode",
    },
    {
        title: "商品ID",
        dataIndex: "goodsId",
    },
    {
        title: "商品名称",
        dataIndex: "goodsName",
    },
    {
        title: "条形码",
        dataIndex: "barCode",
    },
    {
        title: "零售价",
        dataIndex: "retailPrice",
    },
    {
        title: "站点编号",
        dataIndex: "stationNum",
    },
    {
        title: "下发时间",
        dataIndex: "sendTime",
    },
    {
        title: "完成时间",
        dataIndex: "doneTime",
    },
    {
        title: "包流号",
        dataIndex: "packetSn",
    },
    {
        title: "状态",
        dataIndex: "status",
    },
    {
        title: "重试次数",
        dataIndex: "retryTimes",
    },
    // {
    //     title: "分辨率ID",
    //     dataIndex: "resolutionId",
    // },
    // {
    //     title: "部门ID",
    //     dataIndex: "deptId",
    // },
    {
        title: "错误",
        dataIndex: "err",
    },
    {
        title: "分辨率描述",
        dataIndex: "resolutionDesc",
    },
    {
        title: "队列ID",
        dataIndex: "queueId",
    },
];