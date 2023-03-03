import { DBarcode } from './../../types/Barcode';
import { SvgConfig } from './../static/svg.config';
import { IShapeProps } from '@/interface/shape/IShape';
import { stageConfig } from '../static/stage';
import { nanoid } from 'nanoid'
import { svgConfig, canvasConfig } from '../static/shape.config'
import { addShape, getMaxIndex } from './shape.actions'
import { IType } from '@/interface/shape/IStage';
import { getTextDomRect } from '@/utils/dom.utils';
import { previewBarCode, previewQrCode } from '@/api/service/utils';
import { DQrcode, Qrcode } from '@/types/Qrcode';
import { Barcode } from '@/types/Barcode';
import { DynamicText, TextShape } from '@/types/TextShape';
import { DImageShape, ImageShape } from '@/types/ImageShape';
import { RectShape } from '@/types/RectShape';
/**
 * todo: 创建一个矩形
 *
 * */
export const createRect = () => {
    createShape(new RectShape())
}
/* 创建公共类型 */
export const createShape = (config: IShapeProps) => {
    config.x = Math.round(stageConfig.value.w / 2 - config.w / 2)
    config.y =Math.round( stageConfig.value.h / 2 - config.h / 2)
    config.id = nanoid()
    config.z = getMaxIndex() + 1
    addShape(JSON.parse(JSON.stringify(config)))
}

/* 创建文本类型 */
export const createText = () => {
    var textConfig = new TextShape()
    var rect = getTextDomRect(textConfig)
    textConfig.w = Math.round(rect.width)
    textConfig.h = Math.round(rect.height)
    textConfig.text = "普通文本"
    createShape(textConfig)
}
/* 创建svg类型 */
// export const createSVG = (config: PathSvgShape | LineSvgShape) => {
//     var svgConfig = new SvgShape()
//     svgConfig.setChild(config)
//     // svgConfig.config = config
//     createShape(svgConfig)
// }

/* 创建canvas类型 */


// export const createCanvas = () => {
//     canvasConfig.type = IType.CANVAS
//     canvasConfig.hasBorder = false
//     canvasConfig.w = stageConfig.value.w
//     canvasConfig.h = stageConfig.value.h
//     canvasConfig.draggable = false
//     canvasConfig.resizable = false
//     canvasConfig.lock = true
//     createShape(canvasConfig)
// }

/* 创建qrcode类型 */

export const createQrcode = async () => {
    var qrconfig = new Qrcode()
    var qrcode = await previewQrCode(qrconfig)
    if (qrcode.code === 200) {
        qrconfig.src = qrcode.data
        createShape(qrconfig)
    }
}


/* 创建动态qrcode类型 */

export const createDynamicQrcode = async () => {
    var qrconfig = new DQrcode()
    createShape(qrconfig)
}


/* 创建barcode类型 */

export const createBarcode = async () => {
    var barcode = new Barcode()
    var qrcode = await previewBarCode({
        bgcolor: barcode.bgcolor,
        showText: barcode.showText,
        bartext: barcode.bartext,
        textColor: barcode.textColor,
        w: barcode.w,
        h: barcode.h,
        margin: barcode.margin,
    })
    if (qrcode.code === 200) {
        barcode.src = qrcode.data
        createShape(barcode)
    }
}


/* 创建动态barcode类型 */

export const createDynamicBarcode = () => {
    var barcode = new DBarcode()
    createShape(barcode)
}
/* 创建图片类型 */

export const createImage = async (src?: string) => {
    var imageConfig = new ImageShape()
    if (!!src) {
        imageConfig.src = src
        imageConfig.cacheSrc = src
    }
    createShape(imageConfig)
    return imageConfig
}
/* 创建动态图片类型 */

export const createDynamicImage = async (src?: string) => {
    var imageConfig = new DImageShape
    createShape(imageConfig)
    return imageConfig
}



/* 创建动态文字 */

export const createDynamicText = async (text: string, fieldCode: string, fieldId: string) => {
    var config = new DynamicText()
    config.type = IType.DTEXT
    config.text = text
    config.fieldId = fieldId
    config.fieldCode = fieldCode
    var rect = getTextDomRect(config)
    config.w = rect.width
    config.h = rect.height
    config.lineHeight = rect.height;
    createShape(config)
}