import request from "@/utils/request";

// 查询基站管理列表
export function listStation(query) {
  return request({
    url: "/station/station/list",
    method: "get",
    params: query,
  });
}

// 查询基站管理详细
export function getStation(stationId) {
  return request({
    url: "/station/station/" + stationId,
    method: "get",
  });
}

// 新增基站管理
export function addStation(data) {
  return request({
    url: "/station/station",
    method: "post",
    data: data,
  });
}

// 修改基站管理
export function updateStation(data) {
  return request({
    url: "/station/station",
    method: "put",
    data: data,
  });
}

// 删除基站管理
export function delStation(stationId) {
  return request({
    url: "/station/station/" + stationId,
    method: "delete",
  });
}

// 导出基站管理
export function exportStation(query) {
  return request({
    url: "/station/station/export",
    method: "get",
    params: query,
  });
}

export function checkExist(data) {
  return request({
    url: "/station/station/exist",
    method: "post",
    data: data,
  });
}

export function getStationNews() {
  return request({
    url: "/station/station/news",
    method: "get",
  });
}

export function cleanSendQueue(stationId) {
  return request({
    url: "/station/station/cleanSendQueue",
    method: "post",
    data: stationId,
  });
}

/* 查询基站下的所有列表 */
export function manageList(query) {
  return request({
    url: "/v2/station/manage/list",
    method: "get",
    params: query,
  });
}

/* 查询基站下的所有列表 */
export function manageUnbind(query) {
  return request({
    url: "/v2/station/manage/unbind",
    method: "get",
    params: query,
  });
}

/* 查询基站下的所有列表 */
export function manageBind(data) {
  return request({
    url: "/v2/station/manage/bind",
    method: "post",
    data,
  });
}


