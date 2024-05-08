import http from "@/api/config/http";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";

interface LightQueue {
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
export function lightQueueList(query?: IQueryParams): Promise<ITableResponse<LightQueue>> {
  return http.request({
    url: `/queue/light/list`,
    method: "get",
    params: query
  });
}
