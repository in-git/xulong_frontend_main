import { IColor, IType } from '@/interface/shape/IStage'
import { config } from 'process'
import { svgConfig } from '../static/shape.config'
import { SvgConfig, SvgEnumType } from '../static/svg.config'
import { createShape } from './shape.create'

export const createSvgRect = () => {
    svgConfig.type = IType.SVG
    svgConfig.lockAspectRatio = false
    svgConfig.hasBorder=false
    svgConfig.config = new SvgConfig({
        fill: IColor.BLACK,
        type: SvgEnumType.RECT,
        strokeWidth: 1,
        stroke: IColor.BLACK
    });
    createShape(svgConfig)
}

export const createSvgCircle = () => {
    svgConfig.type = IType.SVG
    svgConfig.w = 40
    svgConfig.h = 40
    svgConfig.lockAspectRatio = true
    svgConfig.hasBorder=false
    svgConfig.config = new SvgConfig({
        fill: IColor.BLACK,
        type: SvgEnumType.CIRCLE,
        strokeWidth: 1,
        stroke: IColor.BLACK,
    });
    createShape(svgConfig)
}