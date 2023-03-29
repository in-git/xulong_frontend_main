export interface QueueItem {
    queueId: string;
    tagCode: string;
    goodsId: string;
    goodsName: string;
    barCode: string;
    retailPrice: number;
    stationNum: string;
    sendTime: string;
    doneTime: string | null;
    packetSn: number;
    status: string;
    retryTimes: number | null;
    resolutionId: string;
    deptId: string;
    err: any;
    resolutionDesc: string;
}