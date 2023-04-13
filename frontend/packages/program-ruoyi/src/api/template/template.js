import request from "@/utils/request";

// 查询模板管理列表
export function listTemplate(query) {
  console.log(query,'==============');
  return request({
    url: "/template/template/list",
    method: "get",
    params: query,
  });
}

// 编辑模板
export function editTpl(data) {
  return request({
    url: "/template/template/editTpl",
    method: "push",
    data,
  });
}
// 查询模板管理列表
export function previewTpl(data) {
  return request({
    url: "/template/template/previewTpl",
    method: "post",
    data,
  });
}

// 生成条形码
export function previewBarCode(data) {
  return request({
    url: "/template/template/previewBarCode",
    method: "post",
    data,
  });
}

// 生成二维码
export function previewQrCode(data) {
  return request({
    url: "/template/template/previewQrCode",
    method: "post",
    data,
  });
}

// 查询模板管理详细
export function getTemplate(id) {
  return request({
    url: "/template/template/" + id,
    method: "get",
  });
}


// // 新增模板管理
// export function addTpl(data) {
//   return request({
//     url: "/template/template/addTpl",
//     method: "post",
//     data: data,
//   });
// }

// 新增模板管理
export function saveTpl(data) {
  return request({
    url: "/template/template/saveTpl",
    method: "post",
    data: data,
  });
}

// 新增模板管理
export function testSave(data) {
  return request({
    url: "/template/template/testSave",
    method: "post",
    data: data,
  });
}



// 修改模板管理
export function updateTemplate(data) {
  return request({
    url: "/template/template",
    method: "put",
    data: data,
  });
}

// 批量更新
export function batchUpdateByTpl(data) {
  return request({
    url: "/template/template/batchUpdateByTpl",
    method: "put",
    data: data,
  });
}

// 删除模板管理
export function delTemplate(id) {
  return request({
    url: "/template/template/" + id,
    method: "delete",
  });
}

// 导出模板管理
export function exportTemplate(query) {
  return request({
    url: "/template/template/export",
    method: "get",
    params: query,
  });
}
