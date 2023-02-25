import { IShapeProps } from '@/interface/shape/IShape';
import { stageConfig } from '../static/stage';
import { nanoid } from 'nanoid'
import { rectConfig, textConfig, svgConfig, canvasConfig } from '../static/shape.config'
import { addShape, getMaxIndex } from './shape.actions'
import { IType } from '@/interface/shape/IStage';
import { getTextDomRect, getTextStyle, getTextWidth } from '@/utils/dom.utils';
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
    canvasConfig.draggable=false
    canvasConfig.resizable=false
    canvasConfig.lock=true
    createShape(canvasConfig)
}