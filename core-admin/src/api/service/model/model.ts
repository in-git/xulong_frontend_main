import http from "@/api/config/http";
import { IQuery, IResponse } from "@/interface/http/IAxios";

export interface ResolutionModal {
  id?: number;
  color: string;
  scale: number;
  dpi: number;
  flip: "0" | "1";
  description: string;
  resolutionId: string;
  width: number;
  height: number;
  createTime: string;
  updateTime: string;
}

export const modelList = (query: IQuery) => {
  return http.request({
    url: `/resolution/type/list`,
    method: "get",
    params: query
  });
};
export const queryModel = (isLcd: boolean): Promise<IResponse<ResolutionModal[]>> => {
  return http.request({
    url: `/resolution/type/query`,
    method: "get",
    params: {
      queryType: isLcd ? 0 : 1
    }
  });
};
export const modelDetail = (id: number | string) => {
  return http.request({
    url: `/resolution/type/${id}`,
    method: "get"
  });
};
export const updateModel = (data: ResolutionModal) => {
  return http.request({
    url: `/resolution/type`,
    method: "put",
    data
  });
};

export const createModal = (data: ResolutionModal) => {
  return http.request({
    url: `/resolution/type`,
    method: "post",
    data
  });
};

export const delModel = (id: (number | string)[]) => {
  return http.request({
    url: `/resolution/type/${id}`,
    method: "delete"
  });
};
