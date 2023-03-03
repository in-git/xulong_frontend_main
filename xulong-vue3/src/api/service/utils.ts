import { IResponse } from './../../interface/http/IAxios';
import Axios from 'axios';
// 生成条形码
import { IColor } from '@/interface/shape/IStage';
import http from '../config/http'
import { getToken } from '@/store/utils/user';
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
    textColor: string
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
export function updateFile(url: string, file: File):Promise<IResponse> {
    var formData = new FormData()
    formData.append("file", file)
    return Axios.post(import.meta.env.VITE_BASEURL + url,formData, {
        headers: {
            Authorization: "Bearer " + getToken(),
            ContentType: 'multipart/form-data'
        },
    })
}