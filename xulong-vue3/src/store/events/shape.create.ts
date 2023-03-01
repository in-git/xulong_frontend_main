import { barcodeConfig, qrcodeConfig, imageConfig } from './../static/shape.config';
import { IShapeProps } from '@/interface/shape/IShape';
import { stageConfig } from '../static/stage';
import { nanoid } from 'nanoid'
import { rectConfig, textConfig, svgConfig, canvasConfig } from '../static/shape.config'
import { addShape, getMaxIndex } from './shape.actions'
import { IType } from '@/interface/shape/IStage';
import { getTextDomRect } from '@/utils/dom.utils';
import { previewBarCode, previewQrCode } from '@/api/service/utils';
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
    createShape(textConfig)
}
/* 创建svg类型 */
export const createSVG = (src: string) => {
    svgConfig.type = IType.SVG
    svgConfig.src = src
    svgConfig.hasBorder = false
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
    qrcodeConfig.w = qrcodeConfig.qrconfig.size;
    qrcodeConfig.h = qrcodeConfig.qrconfig.size;
    qrcodeConfig.type = IType.QRCODE
    qrcodeConfig.lockAspectRatio = true
    var qrcode = await previewQrCode(qrcodeConfig.qrconfig)
    if (qrcode.code === 200) {
        qrcodeConfig.src = qrcode.data
        createShape(qrcodeConfig)
    }
}


/* 创建barcode类型 */

export const createBarcode = async () => {
    barcodeConfig.w = 80;
    barcodeConfig.h = 20;
    barcodeConfig.type = IType.BARCODE
    barcodeConfig.lockAspectRatio = true
    var qrcode = await previewBarCode(barcodeConfig.barcodeConfig)
    if (qrcode.code === 200) {
        barcodeConfig.src = qrcode.data
        createShape(barcodeConfig)
    }
}
/* 创建图片类型 */

export const createImage = async (src?: string) => {
    imageConfig.type = IType.IMAGE
    imageConfig.w = 60
    imageConfig.h = 60
    if (!!src) {
        imageConfig.src = src
        imageConfig.cacheSrc = src
    }
    imageConfig.hasBorder = false
    createShape(imageConfig)
    return imageConfig
}
/* 创建动态文字 */

export const createDynamicText = async (text: string) => {
    textConfig.text = text
    textConfig.type = IType.DTEXT
    var rect = getTextDomRect(textConfig)
    textConfig.w = rect.width

    textConfig.h = rect.height
    textConfig.lineHeight = rect.height;
    createShape(textConfig)
}