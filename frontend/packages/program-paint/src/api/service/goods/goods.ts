import http from "@/api/config/http";
import { IQueryParams } from "@/interface/http/IAxios";

// 查询商品信息列表
export function listGoods(query: IQueryParams) {
  return http.request({
    url: "/goods/goods/list",
    method: "get",
    params: query,
  });
}
// 删除商品信息
export function delGoods(goodsId:Array<string>) {
  return http.request({
    url: '/goods/goods/' + goodsId,
    method: 'delete'
  })
}