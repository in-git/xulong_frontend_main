// 生成条形码
import http from '../config/http'

export function previewBarCode(data:any) {
    return http.request({
        url: "/template/template/previewQrCode",
        method: "post",
        data,
    })
}


