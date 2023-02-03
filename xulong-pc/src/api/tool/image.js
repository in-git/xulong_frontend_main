import request from "@/utils/request";

// 生成二维码
export function createQrcode(data) {
  return request({
    url: "template/template/createQrcode",
    method: "post",
    data: data,
  });
}

// 生成条形码
export function createBarcode(data) {
  return request({
    url: "template/template/createBarcode",
    method: "post",
    data: data,
  });
}

export function dithered(data) {
  return request({
    url: "/v2/sys/api/floyd",
    method: "post",
    data: data,
  });
}
