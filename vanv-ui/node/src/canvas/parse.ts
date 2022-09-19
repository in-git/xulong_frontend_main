import { registerFont } from '.';
import { textAlign } from './text';
import { alignType, rectType, textType } from './type';
import { Image } from "canvas"
var qr = require('qr-image');  //需要下载生成二维码依赖
var JsBarcode = require('jsbarcode');
var { createCanvas } = require("canvas");
var canvas = createCanvas();
export let nodeState = {
    /* 解析字体 */
    text(ctx, opt) {
        return new Promise<void>(res => {
            opt.ctx = ctx;
            opt.fillStyle = opt.bgcolor.replace("bg-", "");
            registerFont(process.cwd() + "/src/font/" + opt.fontFamily + ".ttf", { family: opt.fontFamily })
            drawRect(opt);
            drawText(opt);
            res()
        })
    },
    /* 解析矩形 */
    rect(ctx, opt) {
        return new Promise<void>(res => {
            var { borderWidth, bgcolor, borderColor } = opt;
            ctx.fillStyle = bgcolor;
            ctx.strokeWidth = borderWidth;
            ctx.strokeStyle = borderColor;
            ctx.strokeRect(opt.x, opt.y, opt.width, opt.height);
            ctx.fillRect(opt.x, opt.y, opt.width, opt.height);
            res()
        })
    },
    qrcode(ctx, opt) {

        return new Promise<void>(res => {
            var { x, y, qrConfig } = opt
            var image = new Image()
            var buffer = qr.imageSync("123456789", { type: 'png', size: 10 });
            const buf4 = buffer.toString('base64')
            const prefix = "data:image/png;base64,"
            const images = prefix + buf4;
            image.src = images;
            ctx.drawImage(image, x, y, qrConfig.size, qrConfig.size)
            res()
        })
    },
    barcode(ctx, opt) {
        return new Promise<void>(async res => {
            var { x, y, barcodeConfig } = opt;
            var image = new Image();
            JsBarcode(canvas, barcodeConfig.bartext, barcodeConfig);
            var barcode = canvas.toDataURL("image/png");
            image.src = barcode
            ctx.drawImage(image, x, y)
            res();
        })
    },
    image(ctx, opt) {
        return new Promise<void>(res => {
            var { x, y, src, width, height } = opt
            var image = new Image()
            image.src = src;
            ctx.drawImage(image, x, y, width, height)
            res()
        })
    }
}

/* 画矩形 */
function drawRect(opt: rectType) {
    var { x, y, width, height, fillStyle, ctx } = opt;
    ctx.fillStyle = fillStyle;
    ctx.fillRect(x, y, width, height);
}

/* 画字 */
function drawText(opt: textType) {
    const path = process.cwd() + "/src/font/"
    var { text, fontSize, fontFamily, ctx, textColor, textPosition } = opt;
    /* 文字居中 */
    var { x, y } = textAlign[alignType[textPosition]](opt)
    /* 使用字体 */
    registerFont(path + fontFamily + ".ttf", { family: fontFamily })
    ctx.font = fontSize + "px" + " " + fontFamily;
    ctx.fillStyle = textColor
    ctx.fillText(text, x, y + fontSize);
}