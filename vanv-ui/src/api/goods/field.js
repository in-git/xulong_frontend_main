import request from '@/utils/request'

// 查询商品字段列表
export function listField(query) {
  return request({
    url: '/goods/field/list',
    method: 'get',
    params: query
  })
}

// 查询商品字段详细
export function getField(fieldId) {
  return request({
    url: '/goods/field/' + fieldId,
    method: 'get'
  })
}

// 新增商品字段
export function addField(data) {
  return request({
    url: '/goods/field',
    method: 'post',
    data: data
  })
}

// 修改商品字段
export function updateField(data) {
  return request({
    url: '/goods/field',
    method: 'put',
    data: data
  })
}

// 删除商品字段
export function delField(fieldId) {
  return request({
    url: '/goods/field/' + fieldId,
    method: 'delete'
  })
}

// 导出商品字段
export function exportField(query) {
  return request({
    url: '/goods/field/export',
    method: 'get',
    params: query
  })
}

//修改状态
export function changeStatus(fieldId, status) {
  const data = {
    fieldId,
    status
  }
  return request({
    url: '/goods/field/changeStatus',
    method: 'put',
    data: data
  })
}

//验证字段代码的唯一
export function verifyFieldCode(fieldId,fieldCode) {
  const params = {
    fieldId,
    fieldCode
  }
  return request({
    url: '/goods/field/verifyFieldCode',
    method: 'get',
    params: params
  })
}
