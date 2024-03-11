import http from "@/api/config/http";

// eslint-disable-next-line import/prefer-default-export
export function librarySizeList() {
  return http.request({
    url: `/library/size/list`,
    method: "get"
  });
}
