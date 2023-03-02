import { SvgConfig } from './../static/svg.config';
import { barcodeConfig, qrcodeConfig, imageConfig, dynamicTextConfig } from './../static/shape.config';
import { IShapeProps } from '@/interface/shape/IShape';
import { stageConfig } from '../static/stage';
import { nanoid } from 'nanoid'
import { rectConfig, textConfig, svgConfig, canvasConfig } from '../static/shape.config'
import { addShape, getMaxIndex } from './shape.actions'
import { IType } from '@/interface/shape/IStage';
import { getDynamicDomRect, getTextDomRect } from '@/utils/dom.utils';
import { previewBarCode, previewQrCode } from '@/api/service/utils';
import { Qrcode } from '@/types/Qrcode';
import { Barcode } from '@/types/Barcode';
/**
 * todo: 创建一个矩形
 *
 * */
export const createRect = () => {
    rectConfig.type = IType.RECT
    createShape(rectConfig)
}
/* 创建公共类型 */
export const createShape = (config: IShapeProps) => {
    config.x = stageConfig.value.w / 2 - config.w / 2
    config.y = stageConfig.value.h / 2 - config.h / 2
    config.id = nanoid()
    config.z = getMaxIndex() + 1
    addShape(JSON.parse(JSON.stringify(config)))
}

/* 创建文本类型 */
export const createText = () => {
    var rect = getTextDomRect(textConfig)
    textConfig.type = IType.TEXT
    textConfig.w = rect.width
    textConfig.h = rect.height
    textConfig.lineHeight = rect.height;
    textConfig.text = "普通文本"
    createShape(textConfig)
}
/* 创建svg类型 */
export const createSVG = (config: SvgConfig) => {
    svgConfig.type = IType.SVG
    svgConfig.config = config
    createShape(svgConfig)
}

/* 创建canvas类型 */


export const createCanvas = () => {
    canvasConfig.type = IType.CANVAS
    canvasConfig.hasBorder = false
    canvasConfig.w = stageConfig.value.w
    canvasConfig.h = stageConfig.value.h
    canvasConfig.draggable = false
    canvasConfig.resizable = false
    canvasConfig.lock = true
    createShape(canvasConfig)
}

/* 创建qrcode类型 */

export const createQrcode = async () => {
    var qrconfig = new Qrcode(IType.QRCODE)
    console.log(qrconfig);

    qrconfig.w = qrconfig.size;
    qrconfig.h = qrconfig.size;
    qrconfig.type = IType.QRCODE
    qrconfig.minWidth = 30
    qrconfig.minHeight = 30
    qrconfig.lockAspectRatio = true
    var qrcode = await previewQrCode(qrcodeConfig)
    if (qrcode.code === 200) {
        qrconfig.src = qrcode.data
        createShape(qrconfig)
    }
}


/* 创建动态qrcode类型 */

export const createDynamicQrcode = async () => {
    qrcodeConfig.w = qrcodeConfig.size;
    qrcodeConfig.h = qrcodeConfig.size;
    qrcodeConfig.minWidth = 30
    qrcodeConfig.minHeight = 30
    qrcodeConfig.type = IType.DQRCODE
    qrcodeConfig.lockAspectRatio = true
    createShape(qrcodeConfig)
}


/* 创建barcode类型 */

export const createBarcode = async () => {
    var barcode = new Barcode(IType.BARCODE)
    barcode.w = 80;
    barcode.h = 20;
    barcode.type = IType.BARCODE
    barcode.lockAspectRatio = true

    var qrcode = await previewBarCode({
        bgcolor: barcode.bgcolor,
        showText: barcode.showText,
        bartext: barcode.text,
        lineColor: barcode.lineColor,
        w: barcode.w,
        h: barcode.h,
        maring: barcode.margin,
    })
    if (qrcode.code === 200) {
        barcode.src = qrcode.data
        createShape(barcode)
    }
}


/* 创建动态barcode类型 */

export const createDynamicBarcode = async () => {
    barcodeConfig.w = 80;
    barcodeConfig.h = 20;
    barcodeConfig.type = IType.DBARCODE
    barcodeConfig.lockAspectRatio = true
    createShape(barcodeConfig)
}
/* 创建图片类型 */

export const createImage = async (src?: string) => {
    imageConfig.type = IType.IMAGE
    imageConfig.w = 60
    imageConfig.h = 60
    imageConfig.minWidth = 24
    imageConfig.minHeight = 24
    if (!!src) {
        imageConfig.src = src
        imageConfig.cacheSrc = src
    }
    createShape(imageConfig)
    return imageConfig
}
/* 创建动态图片类型 */

export const createDynamicImage = async (src?: string) => {
    imageConfig.type = IType.DIMAGE
    imageConfig.w = 60
    imageConfig.h = 60
    imageConfig.minWidth = 24
    imageConfig.minHeight = 24
    createShape(imageConfig)
    return imageConfig
}



/* 创建动态文字 */

export const createDynamicText = async (keyword: string) => {
    dynamicTextConfig.type = IType.DTEXT
    dynamicTextConfig.keyword = keyword
    var rect = getDynamicDomRect(dynamicTextConfig)
    dynamicTextConfig.w = rect.width
    dynamicTextConfig.h = rect.height
    dynamicTextConfig.lineHeight = rect.height;

    createShape(dynamicTextConfig)
}