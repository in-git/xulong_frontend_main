import request from "@/utils/request";

// 查询价签管理列表
export function listPriceTag(query) {
  return request({
    url: "/priceTag/priceTag/list",
    method: "get",
    params: query,
  });
}

// 查询价签管理详细
export function getPriceTag(tagId) {
  return request({
    url: "/priceTag/priceTag/" + tagId,
    method: "get",
  });
}
// 查询价签管理详细
export function getPowerState() {
  return request({
    url: "/priceTag/priceTag/powerState",
    method: "get",
  });
}

// 新增价签管理
export function addPriceTag(data) {
  return request({
    url: "/priceTag/priceTag",
    method: "post",
    data,
  });
}

// 修改价签管理
export function updatePriceTag(data) {
  return request({
    url: "/priceTag/priceTag",
    method: "put",
    data,
  });
}

// 删除价签管理
export function delPriceTag(tagId) {
  return request({
    url: "/priceTag/priceTag/" + tagId,
    method: "delete",
  });
}

// 导出价签管理
export function exportPriceTag(query) {
  return request({
    url: "/priceTag/priceTag/export",
    method: "get",
    params: query,
  });
}

// 预览图片
export function clickTplPreviewWithGoods(query) {
  return request({
    url: "/priceTag/priceTag/clickTplPreviewWithGoods",
    method: "get",
    params: query,
  });
}

// 保存下发
export function saveAndSend(data) {
  return request({
    url: "/priceTag/priceTag/saveAndSend",
    method: "put",
    data,
  });
}

// 文件上传
export function upload(data) {
  return request({
    url: "/priceTag/priceTag/upload",
    method: "post",
    data,
  });
}

/* 固件上传 */
export function upgrade(data) {
  return request({
    url: "/firmware/firmware/upgrade",
    method: "post",
    data,
  });
}

// 批量绑定模板接口
export function downloadTemplate(query) {
  return request({
    url: "/priceTag/priceTag/template",
    method: "get",
    params: query,
  });
}
// 批量绑定模板接口
export function light(query) {
  return request({
    url: "priceTag/priceTag/light",
    method: "get",
    params: query,
  });
}

// 查询模板绑定的id:templateId
export function countEPTsUnderTpl(query) {
  return request({
    url: "priceTag/priceTag/countEPTsUnderTpl",
    method: "get",
    params: query,
  });
}

// 查询模板绑定的id:templateId
export function base64ToBmp(data) {
  return request({
    url: "priceTag/priceTag/base64ToBmp",
    method: "POST",
    data,
  });
}
