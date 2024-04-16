import http from "@/api/config/http";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";

interface QueueLight {
  queueId: string;
  tagCode: string;
  stationNum: string;
  lightTimes: number;
  sendTime: string;
  doneTime?: any;
  retryTimes: number;
  status: string;
  deptId: string;
}
// eslint-disable-next-line import/prefer-default-export
export function queueLightList(query?: IQueryParams): Promise<ITableResponse<QueueLight>> {
  return http.request({
    url: `/queue/light/list`,
    method: "get",
    params: query
  });
}
