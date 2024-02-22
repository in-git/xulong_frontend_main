export interface Station {
  stationId: string;
  stationNum: string;
  stationName: string;
  stationIp: string;
  mac: string;
  status: string;
  deptId: string;
  rangeTag: number;
  sendTimes: number;
  createTime: string;
  retainSend: number;
}
/* 新基站 */
export interface NewStation {
  action: string;
  stationNum: string;
  stationIp: string;
  mac: string;
  time: string;
}
