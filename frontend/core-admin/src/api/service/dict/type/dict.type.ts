// system/dict/data/list

import http from "@/api/config/http";
import { IQueryParams } from "@/interface/http/IAxios";

export const listDictType = (query: IQueryParams) => {
  return http.request({
    url: `/system/dict/data/list`,
    method: "get",
    params: query
  });
};

export const addDictType = (data: any) => {
  return http.request({
    url: `/system/dict/data`,
    method: "post",
    data
  });
};

export const updateDictType = (data: any) => {
  return http.request({
    url: `/system/dict/data`,
    method: "put",
    data
  });
};

export const delDictType = (id: number) => {
  return http.request({
    url: `/system/dict/data/${id}`,
    method: "delete"
  });
};

export const getDictType = (id: number) => {
  return http.request({
    url: `/system/dict/data/${id}`,
    method: "get"
  });
};
