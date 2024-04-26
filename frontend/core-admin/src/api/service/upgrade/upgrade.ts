import http from "@/api/config/http";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";

export interface QueueUpgrade {
  queueId: string;
  tagCode: string;
  stationNum: string;
  sendTime: string;
  doneTime: null;
  retryTimes: number;
  fwVersion: string;
  fwTarget: string;
  status: string;
  username: null;
  operator: null;
  deptId: string;
}
// eslint-disable-next-line import/prefer-default-export
export function queueUpgradeList(query?: IQueryParams): Promise<ITableResponse<QueueUpgrade>> {
  return http.request({
    url: `/queue/upgrade/list`,
    method: "get",
    params: query
  });
}
