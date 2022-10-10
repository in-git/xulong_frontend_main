	import Request from "./http.js"
	export const login=function(data){
		return Request.post("login",data)
	}
	/* 商品列表 */
	export const goodsList=function(){
		return Request.get("goods/goods/list")
	}