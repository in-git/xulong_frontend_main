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
export interface QueueGroup {
  total: number;
  suc: number;
  timeout: number;
  wait: number;
  createTime: string;
  batchName: string;
  triggerType: string;
  deptId: string;
  storeName: string;
}
