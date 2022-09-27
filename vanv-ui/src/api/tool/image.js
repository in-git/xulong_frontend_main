import request from '@/utils/request'

// 生成二维码
export function createQrcode(data) {
  return request({
    url: "template/template/createQrcode",
    method: "post",
    params: data,
  });
}

// 生成条形码
export function createBarcode(data) {
  return request({
    url: "template/template/createBarcode",
    method: "post",
    params: data,
  });
}
