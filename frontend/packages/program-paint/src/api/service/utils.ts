import { IResponse } from "./../../interface/http/IAxios";
import Axios, { AxiosResponse } from "axios";
// 生成条形码
import { IColor } from "@/interface/shape/IStage";
import http from "../config/http";
import { getToken } from "@/store/modules/user/utils";
import { RedisEnum } from "@/data/system/redis.enum";

const BASE_URL = import.meta.env.VITE_BASEURL;
type qrcode = {
  text: string;
  /* 二维码的大小 */
  size: number;
  bgcolor: IColor;
  textColor: IColor;
  margin: number;
};

/* 预览二维码 */
export function previewQrCode(data: qrcode) {
  return http.request({
    url: "/template/template/previewQrCode",
    method: "post",
    data,
  });
}

type barcode = {
  bgcolor: string;
  showText: string;
  text: string;
  textColor: string;
  w: string | number;
  h: string | number;
  margin: string | number;
};

/* 预览条形码 */
export function previewBarCode(data: barcode) {
  return http.request({
    url: "/template/template/previewBarCode",
    method: "post",
    data,
  });
}

type dithered = {
  str: string;
  color: string;
  width: number;
  height: number;
};

/* 图片防抖 */
export function dithered(data: dithered) {
  return http.request({
    url: "/v2/sys/api/floyd",
    method: "post",
    data: data,
  });
}
const uploadURL = `/v2/sys/api/upload`;
/* 上传文件 */
export function updateFile(
  file: File,
  url: string = uploadURL
): Promise<AxiosResponse<IResponse<any>>> {
  var formData = new FormData();
  formData.append("file", file);
  return Axios.post(BASE_URL + url, formData, {
    headers: {
      Authorization: "Bearer " + getToken(),
      ContentType: "multipart/form-data",
    },
  });
}

/**
 * todo:向服务器添加/更新消息
 *
 * */

type KV = {
  keyword: RedisEnum;
  content: string;
};
export const addFromRedis = (data: KV) => {
  return http.request({
    url: "/v2/sys/api/redis",
    method: "post",
    data,
  });
};

/**
 * todo: 从服务器获取消息
 *
 * */
export const getFromRedis = (keyword: RedisEnum) => {
  return http.request({
    url: `v2/sys/api/redis?keyword=${keyword}`,
    method: "get",
  });
};

/**
 * todo: 删除一个消息
 *
 * */
export const delFromRedis = (keyword: RedisEnum) => {
  return http.request({
    url: `v2/sys/api/redis/${keyword}`,
    method: "get",
  });
};

// 批量绑定模板接口
export function downloadTemplate(query: { type: string,uploadUrl:string }) {
  return http.request({
    url:query.uploadUrl,
    method: "get",
    params: query,
  });
}

// 通用下载方法
export function downloadSystemFile(fileName: string) {
  window.location.href =
    BASE_URL +
    "/common/download?fileName=" +
    encodeURI(fileName) +
    "&delete=" +
    true;
}

/* 获取版本信息 */
export function getVersion() {
  return http.request({
    url: "/common/version",
    method: "get",
  });
}

export const compressImage = (data: { str: string; max: number }) => {
  return http.request({
    url: "/v2/sys/api/image/compress",
    method: "post",
    data,
  });
};
