import http from "@/api/config/http";
import { IQuery, ITableResponse } from "@/interface/http/IAxios";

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
export function lightQueueList(query?: IQuery): Promise<ITableResponse<LightQueue>> {
  return http.request({
    url: `/queue/light/list`,
    method: "get",
    params: query
  });
}
