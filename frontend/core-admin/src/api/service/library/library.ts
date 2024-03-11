import http from "@/api/config/http";
import { Library } from "./types";

// eslint-disable-next-line import/prefer-default-export
export function libraryList() {
  return http.request({
    url: `/library/library/list`,
    method: "get"
  });
}

export function uploadFileToLibrary(data: Library) {
  return http.request({
    url: `/library/library`,
    method: "post",
    data
  });
}
