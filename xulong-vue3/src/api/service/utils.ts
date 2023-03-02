// 生成条形码
import http from '../config/http'

export function previewQrCode(data: any) {
    return http.request({
        url: "/template/template/previewQrCode",
        method: "post",
        data,
    })
}


type barcode = {
    bgcolor: string,
    showText: string
    bartext: string
    lineColor: string
    w: string | number
    h: string | number
    maring: string | number
}
export function previewBarCode(data: barcode) {
    return http.request({
        url: "/template/template/previewBarCode",
        method: "post",
        data,
    })
}

type dithered = {
    "str": string,
    "color": string,
    "width": number,
    "height": number
}
export function dithered(data: dithered) {
    return http.request({
        url: "/v2/sys/api/floyd",
        method: "post",
        data: data,
    });
}
