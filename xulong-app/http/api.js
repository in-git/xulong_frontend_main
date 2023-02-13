import Request from "./http.js"
export const login = function (data) {
	return Request.post("login", data)
}
/* 商品列表 */
export const goodsList = function (query) {
	return Request.get("goods/goods/list", query)
}

// 查询价签管理列表
export function listPriceTag(query) {
	return Request.get('/priceTag/priceTag/list', query)
}


// 查询价签管理详细
export function getPriceTag(tagId) {
	return Request.fetch('/priceTag/priceTag', tagId)
}
// 查询价签管理详细
export function getTagInfoByCode(tagId) {
	return Request.get('/priceTag/priceTag/getTagInfoByCode', tagId)
}



// 获取用户详细信息
export function getInfo() {
	return Request.get('/getInfo')
}

// 预览图片
export function clickTplPreviewWithGoods(query) {
	return Request.get('/priceTag/priceTag/clickTplPreviewWithGoods', query)
}


export function listSendqueue(query) {
	return Request.get('/sendqueue/sendqueue/list', query)
}

// 查询基站管理列表
export function listStation(query) {
	return Request.get('/station/station/list', query)
}
/* 模板列表 */
export function listTemplate(query) {
	return Request.get("/template/template/list", query)
}
// 保存下发
export function saveAndSend(data) {
	console.log(data);
	return Request.put('/priceTag/priceTag/saveAndSend', data)
}
// 更新价签
export function updatePriceTag(data) {
	return Request.put('/priceTag/priceTag', data)
}
// 修改商品信息
export function updateGoods(data) {
	return Request.put('/goods/goods', data)
}

// 根据商品ID获取商品信息
export function getGoods(goodsId) {
	return Request.fetch('/goods/goods', goodsId)
}

// 根据商品ID获取商品信息
export function findGoodsByBarcode(barCode) {
	return Request.get('/goods/goods/findGoodsByBarcode', barCode)
}

/* 清除数据 */
export function cleanSendQueue(stationId) {
	return Request.post("/station/station/cleanSendQueue",stationId)
}
/* 清除数据 */
export function delStation(stationId) {
	return Request.delete("/station/station/" + stationId)
}