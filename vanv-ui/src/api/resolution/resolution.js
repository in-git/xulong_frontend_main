import request from '@/utils/request'

// 查询resolution列表
export function listResolution(query) {
  return request({
    url: '/resolution/resolution/list',
    method: 'get',
    params: query
  })
}

// 查询resolution详细
export function getResolution(id) {
  return request({
    url: '/resolution/resolution/' + id,
    method: 'get'
  })
}

// 新增resolution
export function addResolution(data) {
  return request({
    url: '/resolution/resolution',
    method: 'post',
    data: data
  })
}

// 修改resolution
export function updateResolution(data) {
  return request({
    url: '/resolution/resolution',
    method: 'put',
    data: data
  })
}

// 删除resolution
export function delResolution(id) {
  return request({
    url: '/resolution/resolution/' + id,
    method: 'delete'
  })
}

// 导出resolution
export function exportResolution(query) {
  return request({
    url: '/resolution/resolution/export',
    method: 'get',
    params: query
  })
}