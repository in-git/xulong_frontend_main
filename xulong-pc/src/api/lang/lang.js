import request from '@/utils/request'

// 查询lang列表
export function listLang(query) {
  return request({
    url: '/lang/lang/list',
    method: 'get',
    params: query
  })
}

// 查询lang详细
export function getLang(id) {
  return request({
    url: '/lang/lang/' + id,
    method: 'get'
  })
}

// 新增lang
export function addLang(data) {
  return request({
    url: '/lang/lang',
    method: 'post',
    data: data
  })
}

// 修改lang
export function updateLang(data) {
  return request({
    url: '/lang/lang',
    method: 'put',
    data: data
  })
}

// 删除lang
export function delLang(id) {
  return request({
    url: '/lang/lang/' + id,
    method: 'delete'
  })
}

// 导出lang
export function exportLang(query) {
  return request({
    url: '/lang/lang/export',
    method: 'get',
    params: query
  })
}