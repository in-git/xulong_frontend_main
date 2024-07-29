import http from "@/api/config/http";
import { IQueryParams } from "@/interface/http/IAxios";

// eslint-disable-next-line import/prefer-default-export
export function mediaQueue(query?: IQueryParams) {
  return http.request({
    url: `/media/queue/list`,
    method: "get",
    params: query
  });
}
