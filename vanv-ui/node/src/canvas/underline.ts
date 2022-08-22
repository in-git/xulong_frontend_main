
/* 画下划线 */
export const drawUnderline = (ctx, opt) => {
    var { x, y, text } = opt;
    var { width, actualBoundingBoxAscent } = ctx.measureText(text)
    ctx.beginPath()
    ctx.fillStyle = "#000"
    ctx.moveTo(x, y + actualBoundingBoxAscent)
    ctx.lineTo(x + width, y + actualBoundingBoxAscent)
    ctx.stroke()
    ctx.closePath()
}