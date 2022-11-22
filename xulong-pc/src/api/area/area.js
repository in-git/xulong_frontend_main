import request from '@/utils/request'

// 查询area列表
export function listArea(query) {
  return request({
    url: '/area/area/list',
    method: 'get',
    params: query
  })
}

// 查询area详细
export function getArea(areaId) {
  return request({
    url: '/area/area/' + areaId,
    method: 'get'
  })
}

// 新增area
export function addArea(data) {
  return request({
    url: '/area/area',
    method: 'post',
    data: data
  })
}

// 修改area
export function updateArea(data) {
  return request({
    url: '/area/area',
    method: 'put',
    data: data
  })
}

// 删除area
export function delArea(areaId) {
  return request({
    url: '/area/area/' + areaId,
    method: 'delete'
  })
}

// 导出area
export function exportArea(query) {
  return request({
    url: '/area/area/export',
    method: 'get',
    params: query
  })
}