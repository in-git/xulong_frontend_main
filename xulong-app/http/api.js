import Request from "./http.js"
export const login = function(data) {
	return Request.post("login", data)
}
/* 商品列表 */
export const goodsList = function() {
	return Request.get("goods/goods/list")
}

// 查询价签管理列表
export function listPriceTag(query) {
	return Request.get('/priceTag/priceTag/list', query)
}


// 查询价签管理详细
export function getPriceTag(tagId) {
	return Request.get('/priceTag/priceTag/', tagId)
}

// 获取用户详细信息
export function getInfo() {
	return Request.get('/getInfo')
}


export function listSendqueue(query) {
	return Request.get('/sendqueue/sendqueue/list')
}

// 查询基站管理列表
export function listStation(query) {
	return Request.get('/station/station/list')
}
