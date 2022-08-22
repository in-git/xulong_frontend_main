import { drawUnderline } from "./underline";

/* 这里使用枚举来替代原始方法名 */
export const textAlign = {
    center(opt) {
        var { ctx, x, y, width, text } = opt;
        ctx.textAlign = "center"
        x += width / 2
        return {
            x, y
        }
    },
    left(opt) {
        var { x, y } = opt
        return {
            x, y
        }
    },
    right(opt) {
        var { ctx, x, y, width, text } = opt
        ctx.textAlign = "right"
        x += width
        return {
            x, y
        }
    },
    /* 水平垂直居中 */
    verticalCenter(opt) {
        var { ctx, x, y, height, text, width, fontSize } = opt
        ctx.textAlign = "center"
        ctx.textBaseline = "middle"
        y = y + height / 2 - fontSize
        x = x + width / 2
        if (opt.underline !== 'none') {
            drawUnderline(ctx, opt);
        }
        return {
            x, y
        }
    },
    // 水平中间靠左
    verticalLeft(opt) {
        var { ctx, x, y, height, text, fontSize } = opt
        ctx.textAlign = "left"
        ctx.textBaseline = "middle"
        y = y + height / 2 - fontSize
        x = 0
        return {
            x, y
        }
    },
    /* 水平居中靠右 */
    verticalRight(opt) {
        var { ctx, x, y, height, text, width, fontSize } = opt
        ctx.textAlign = "right"
        ctx.textBaseline = "middle"
        y = y + height / 2 - fontSize
        x = x + width
        return {
            x, y
        }
    },
    /* 左下 */
    leftBottom(opt) {
        var { ctx, x, y, height, text,fontSize } = opt
        ctx.textAlign = "left"
        var { actualBoundingBoxAscent, } = ctx.measureText(text)
        y = y + height-fontSize - actualBoundingBoxAscent/2
        x = 0
        return {
            x, y
        }
    },
    /* 底部居中 */
    bottomCenter(opt) {
        var { ctx, x, y, height, text, width } = opt
        ctx.textAlign = "center"
        var { actualBoundingBoxAscent, } = ctx.measureText(text)
        y = y + height - actualBoundingBoxAscent * 2
        x = x + width / 2 - ctx.measureText(text).width / 2
        return {
            x, y
        }
    },
    /* 底部靠右 */
    bottomRight(opt) {
        var { ctx, x, y, height, text, width } = opt
        ctx.textAlign = "right"
        var { actualBoundingBoxAscent, } = ctx.measureText(text)
        y = y + height - actualBoundingBoxAscent * 2
        x = x + width 
        return {
            x, y
        }
    }
}
