import http from "@/api/config/http";
import { IQueryParams } from "@/interface/http/IAxios";

export interface MediaQueue {
  queueId: string;
  mediaId: string;
  resolutionId: string;
  goodsId: string;
  goodsName: string;
  barCode: string;
  retailPrice: null;
  memberPrice: null;
  salePrice: null;
  sendTime: string;
  doneTime: null;
  retryTimes: null;
  status: string;
  triggerType: string;
  deptId: string;
  nlast: number;
}

export function fetchMediaQueue(query: IQueryParams) {
  return http.request({
    url: `/media/queue/list`,
    method: "get",
    params: query
  });
}
