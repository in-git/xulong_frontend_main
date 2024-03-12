import http from "@/api/config/http";
import { IQueryParams } from "@/interface/http/IAxios";
import { Library } from "./types";

// eslint-disable-next-line import/prefer-default-export
export function libraryList(query: IQueryParams) {
  return http.request({
    url: `/library/library/list`,
    method: "get",
    params: query
  });
}

export function createLibrary(data: Library) {
  return http.request({
    url: `/library/library`,
    method: "post",
    data
  });
}

export function updateLibrary(data: Library) {
  return http.request({
    url: `/library/library`,
    method: "put",
    data
  });
}

export const deleteLibrary = (ids: string[]) => {
  return http.request({
    url: `/library/library/${ids.join(",")}`,
    method: "delete"
  });
};
