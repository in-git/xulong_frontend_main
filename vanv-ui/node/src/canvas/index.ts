import { Canvas, registerFont } from "canvas";
let canvasInstance: any = undefined
export const getCtx = (width: number, height: number) => {
    const kanvas = getCanvas(width, height);
    return kanvas.getContext("2d")
}
/* 获取canvas实例 */
export const getCanvas = (width: number, height: number) => {
     canvasInstance = new Canvas(width, height, "image");
    return canvasInstance
}
/* 导出图片 */
export const exportImage = (kanvas, callback: Function) => {
    kanvas.toDataURL('image/png', 1, (err, png) => {
        callback(png)
    })
}
export {
    canvasInstance,
    registerFont
}