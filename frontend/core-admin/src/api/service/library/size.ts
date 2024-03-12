import http from "@/api/config/http";
import { LibrarySize } from "./types";

// eslint-disable-next-line import/prefer-default-export
export function librarySizeList() {
  return http.request({
    url: `/library/size/list`,
    method: "get"
  });
}
export function createLibrarySize(data: LibrarySize) {
  return http.request({
    url: `/library/size`,
    method: "post",
    data
  });
}
