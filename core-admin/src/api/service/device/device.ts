import http from "@/api/config/http";
import { IQuery, IResponse } from "@/types/http/IAxios";

// 删除价签管理

export function mediaDeviceList(query: IQuery): Promise<IResponse<any>> {
  return http.request({
    url: `/media/device/list`,
    method: "get",
    params: query
  });
}
