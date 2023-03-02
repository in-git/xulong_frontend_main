// 生成条形码
import { IColor } from '@/interface/shape/IStage';
import http from '../config/http'
type qrcode = {
    text: string;
    /* 二维码的大小 */
    size: number;
    bgcolor: IColor;
    textColor: IColor;
    margin: number;
}
export function previewQrCode(data: qrcode) {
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
    margin: string | number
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
