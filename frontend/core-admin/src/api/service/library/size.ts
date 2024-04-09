import http from "@/api/config/http";
import { LibrarySize } from "./types";

// eslint-disable-next-line import/prefer-default-export
export function librarySizeList() {
  return http.request({
    url: `/library/size/list`,
    method: "get"
  });
}

export function deleteLibrarySize(ids: string[]) {
  return http.request({
    url: `/library/size/${ids.join(",")}`,
    method: "delete"
  });
}

export function createLibrarySize(data: LibrarySize) {
  return http.request({
    url: `/library/size`,
    method: "post",
    data
  });
}

export function updateLibrarySize(data: LibrarySize) {
  return http.request({
    url: `/library/size`,
    method: "put",
    data
  });
}

export const getLibrarySize = (id: string) => {
  return http.request({
    url: `/library/size/${id}`,
    method: "get"
  });
};
