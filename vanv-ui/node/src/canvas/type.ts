/*  */
export type stageConfig = {
    width: number,
    height: number,
}

export type stateType = "text" | "rect" | "image" | "icon";

export type textType = {
    x: number,                  /* 坐标x */
    y: number,                  /* 坐标y */
    text: string,               /* 文本 */
    fontSize: string,           /* 字体大小 */
    fontFamily: string,         /* 字体 */
    underline: boolean,         /* 是否有下划线 */
    width: number,
    textColor: string,
    height: number,
    [key: string]: any,
    ctx: any,
    textPosition: string,
}
export type rectType = {
    x: number,
    y: number,
    width: number,
    height: number,
    fillStyle: string,
    ctx: any
}

export enum alignType {
    "justify-content-start" = "left",
    "justify-content-end" = "right",
    "justify-content-center" = "center",
    "algin-items-start" = "top",
    "algin-items-end" = "bottom",
    "algin-items-center" = "middle",
    "align-items-center justify-content-center" = "verticalCenter",
    "justify-content-start align-items-center" = "verticalLeft",
    "justify-content-end align-items-center" = "verticalRight",
    "justify-content-start align-items-end" = "leftBottom",
    "justify-content-center align-items-end" = "bottomCenter",
    "justify-content-end align-items-end" = "bottomRight"
}