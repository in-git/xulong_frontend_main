import http from "@/api/config/http";
import { IQuery } from "@/interface/http/IAxios";

// eslint-disable-next-line import/prefer-default-export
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
