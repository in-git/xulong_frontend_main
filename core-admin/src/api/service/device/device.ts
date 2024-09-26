import http from "@/api/config/http";
import { IQuery, IResponse } from "@/interface/http/IAxios";

// 删除价签管理
// eslint-disable-next-line import/prefer-default-export
export function mediaDeviceList(query: IQuery): Promise<IResponse<any>> {
  return http.request({
    url: `/media/device/list`,
    method: "get",
    params: query
  });
}
