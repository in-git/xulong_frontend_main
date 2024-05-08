import http from "@/api/config/http";
import { IQueryParams, IResponse } from "@/interface/http/IAxios";

// 删除价签管理
// eslint-disable-next-line import/prefer-default-export
export function mediaDeviceList(query: IQueryParams): Promise<IResponse<any>> {
  return http.request({
    url: `/media/device/list`,
    method: "get",
    params: query
  });
}
