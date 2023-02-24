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
const createDom = (text: string, fontSize: number = 12, fontFamily = "微软雅黑", whiteSpace = "wrap") => {
    var div = document.createElement("div");
    div.hidden = true
    div.innerHTML = text
    div.style.display = "inline-block"
    div.style.fontFamily = fontFamily
    div.style.lineHeight = "normal"
    div.style.whiteSpace = whiteSpace
    div.style.fontSize = fontSize + 'px'
    document.body.append(div)
    return div
}
export const getTextDomRect = (text: string, fontSize: number = 12, fontFamily = "微软雅黑", whiteSpace = "initial") => {
    var div = createDom(text, fontSize, fontFamily, whiteSpace)
    var domRect = div.getBoundingClientRect()
    div.remove()
    return domRect
}

export const getTextStyle = (text: string, fontSize: number = 12, fontFamily = "微软雅黑", whiteSpace = "initial") => {
    var div = createDom(text, fontSize, fontFamily, whiteSpace)
    var style = getComputedStyle(div)
    div.remove()
    return style
}