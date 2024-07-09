import http from "@/api/config/http";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";

export const listDictType = (query: IQueryParams) => {
  return http.request<ITableResponse<DictType>>({
    url: `/system/dict/type/list`,
    method: "get",
    params: query
  });
};
// 生成其他的接口
export const getDictType = (id: string) => {
  return http.request({
    url: `/system/dict/type/${id}`,
    method: "get"
  });
};

export const addDictType = (data: any) => {
  return http.request({
    url: `/system/dict/type`,
    method: "post",
    data
  });
};

export const updateDictType = (data: any) => {
  return http.request({
    url: `/system/dict/type`,
    method: "put",
    data
  });
};

export const delDictType = (id: string) => {
  return http.request({
    url: `/system/dict/type/${id}`,
    method: "delete"
  });
};
