import http from "@/api/config/http";
import { ITime } from "@/data/system/selection";
import { IQuery } from "@/interface/http/IAxios";

export function mediaQueue(query?: IQuery) {
  return http.request({
    url: `/media/queue/list`,
    method: "get",
    params: query
  });
}
export const mediaGroupQueue = (query: IQuery) => {
  return http.request({
    url: `/media/queue/groupsList`,
    method: "get",
    params: query
  });
};
export const exportQueue = (query: ITime) => {
  fileTemplate(`/media/queue/export`, {
    type: query.time,
    value: query.value
  });
};
