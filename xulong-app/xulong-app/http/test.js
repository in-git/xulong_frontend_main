	import Request from "./http.js"
	export const login=function(data){
		return Request.post("login",data)
	}
	export const getInfo=function(){
		return Request.get("goods/field/list")
	}