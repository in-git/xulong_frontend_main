import request from '@/utils/request'

// 查询价签管理列表
export function listPriceTag(query) {
  return request({
    url: '/priceTag/priceTag/list',
    method: 'get',
    params: query
  })
}

// 选择模板列表
export function clickTplPreviewWithGoods(query) {
  return request({
    url: '/priceTag/priceTag/clickTplPreviewWithGoods',
    method: 'get',
    params: query
  })
}

// 查询价签管理详细
export function getPriceTag(tagId) {
  return request({
    url: '/priceTag/priceTag/' + tagId,
    method: 'get'
  })
}

// 新增价签管理
export function addPriceTag(data) {
  return request({
    url: '/priceTag/priceTag',
    method: 'post',
    data: data
  })
}

// 修改价签管理
export function updatePriceTag(data) {
  return request({
    url: '/priceTag/priceTag',
    method: 'put',
    data: data
  })
}

// 保存下发
export function saveAndSend(data) {
  return request({
    url: '/priceTag/priceTag/saveAndSend',
    method: 'put',
    data: data
  })
}

// 删除价签管理
export function delPriceTag(tagId) {
  console.log(tagId);
  return request({
    url: '/priceTag/priceTag/' + tagId,
    method: 'delete'
  })
}

// 导出价签管理
export function exportPriceTag(query) {
  return request({
    url: '/priceTag/priceTag/export',
    method: 'get',
    params: query
  })
}

//验证价签code的唯一
export function verifyTagCode(tagId,tagCode) {
  const params = {
    tagId,
    tagCode
  }
  return request({
    url: '/priceTag/priceTag/verifyTagCode',
    method: 'get',
    params: params
  })
}

// 下载模板
export function downImportTemplate() {
  return request({
    url: '/priceTag/priceTag/downImportTemplate',
    method: 'get'
  })
}

//查询所有的商品信息
export function findGoods() {
  return request({
    url: '/goods/goods/findGoods',
    method: 'get'
  })
}

//价签商品解绑
export function tagGoodsUntie(tagId) {
  return request({
    url: '/priceTag/priceTag/tagGoodsUntie/'+tagId,
    method: 'put'
  })
}

/* 导出图片 */
export function getBmpImage(data){
  return request({
    url:"/priceTag/priceTag/base64ToBmp",
    method:"post",
    data
  })
}