import { DynamicTextType } from './../store/static/shape.config';
import { TextType } from '@/store/static/shape.config';

/**
 * 描述:测试文本宽度
 *  */
export const getTextWidth = (text: string, font: string = "12px 微软雅黑") => {
    var canvas = document.createElement("canvas")
    canvas.id = "__canvas__"
    document.body.append(canvas);
    var kanvas = document.querySelector("#__canvas__") as HTMLCanvasElement;
    const ctx = kanvas.getContext("2d") as CanvasRenderingContext2D;
    ctx.font = font
    ctx.textBaseline = "middle"
    var info = ctx.measureText(text)
    canvas.remove()
    return info
}
/**
 * todo:
 *
 * */
const createDom = (config: any, text: string) => {
    var div = document.createElement("div");
    div.hidden = true
    div.innerHTML = text
    div.style.display = "inline-block"
    div.style.fontFamily = config.fontFamily
    div.style.lineHeight = "normal"
    div.style.whiteSpace = config.wrap ? 'nowrap' : "initial"
    div.style.fontSize = config.fontSize + 'px'
    document.body.append(div)
    return div
}
export const getTextDomRect = (config: TextType) => {
    var div = createDom(config, config.text)
    var domRect = div.getBoundingClientRect()
    div.remove()
    return domRect
}
export const getDynamicDomRect = (config: DynamicTextType) => {
    var { prefix, suffix, keyword } = config
    var div = createDom(config, prefix + suffix + keyword)
    var domRect = div.getBoundingClientRect()
    div.remove()
    return domRect
}
export const getTextStyle = (config: TextType) => {
    var div = createDom(config, config.text)
    var style = getComputedStyle(div)
    div.remove()
    return style
}