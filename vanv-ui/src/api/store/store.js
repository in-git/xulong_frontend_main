import request from '@/utils/request'

// 查询store列表
export function listStore(query) {
  return request({
    url: '/store/store/list',
    method: 'get',
    params: query
  })
}

// 查询store详细
export function getStore(id) {
  return request({
    url: '/store/store/' + id,
    method: 'get'
  })
}

// 新增store
export function addStore(data) {
  return request({
    url: '/store/store',
    method: 'post',
    data: data
  })
}

// 修改store
export function updateStore(data) {
  return request({
    url: '/store/store',
    method: 'put',
    data: data
  })
}

// 删除store
export function delStore(id) {
  return request({
    url: '/store/store/' + id,
    method: 'delete'
  })
}

// 导出store
export function exportStore(query) {
  return request({
    url: '/store/store/export',
    method: 'get',
    params: query
  })
}