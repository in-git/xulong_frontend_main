import http from "@/api/config/http";
import { IQueryParams } from "@/interface/http/IAxios";

// eslint-disable-next-line import/prefer-default-export
export function lightQueueList(query?: IQueryParams) {
  return http.request({
    url: `/queue/light/list`,
    method: "get",
    params: query
  });
}
