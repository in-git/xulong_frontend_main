import request from '@/utils/request'

// 查询商品信息列表
export function listGoods(query) {
  return request({
    url: '/goods/goods/list',
    method: 'get',
    params: query
  })
}

// 查询商品信息详细
export function getGoods(goodsId) {
  return request({
    url: '/goods/goods/' + goodsId,
    method: 'get'
  })
}

// 新增商品信息
export function addGoods(data) {
  return request({
    url: '/goods/goods',
    method: 'post',
    data: data
  })
}

// 修改商品信息
export function updateGoods(data) {
  return request({
    url: '/goods/goods',
    method: 'put',
    data: data
  })
}

// 删除商品信息
export function delGoods(goodsId) {
  return request({
    url: '/goods/goods/' + goodsId,
    method: 'delete'
  })
}

// 导出商品信息
export function exportGoods(query) {
  return request({
    url: '/goods/goods/export',
    method: 'get',
    params: query
  })
}
// 查询商品扩展字段
export function findGoodsExpandFields() {
  return request({
    url: '/goods/goods/findGoodsExpandFields',
    method: 'get'
  })
}

// 下载导入模板
export function downImportTemplate() {
  return request({
    url: '/goods/goods/downImportTemplate',
    method: 'get'
  })
}

// 下载改价模板
export function downPriceTemplate() {
  return request({
    url: '/goods/goods/downPriceTemplate',
    method: 'get'
  })
}

//验证商品条形码的唯一
export function verifyBarCode(goodsId,barCode) {
  const params = {
    goodsId,
    barCode
  }
  return request({
    url: '/goods/goods/verifyBarCode',
    method: 'get',
    params: params
  })
}
