import { RectSvgShape, SvgShape } from '@/types/SvgShape';
import { LineSvgConfig, PathSvgConfig } from './../static/svg.config';
import { IColor, IType } from '@/interface/shape/IStage'
import { config } from 'process'
import { svgConfig } from '../static/shape.config'
import { SvgConfig, SvgEnumType } from '../static/svg.config'
import { createShape } from './shape.create'
import { star } from '../static/svg.path';

export const createSvgRect = () => {
    var svgConfig = new SvgShape({
        lockAspectRatio: false,
        hasBorder: false,
    })
    svgConfig.setSvg({
        fill: IColor.BLACK,
        strokeWidth: 1,
        stroke: IColor.BLACK
    })
    var rect = new RectSvgShape()
    svgConfig.setChild(rect)
    createShape(svgConfig)
}

export const createSvgCircle = () => {
    svgConfig.type = IType.SVG
    svgConfig.w = 40
    svgConfig.h = 40
    svgConfig.lockAspectRatio = true
    svgConfig.hasBorder = false
    svgConfig.config = new SvgConfig({
        fill: IColor.BLACK,
        type: SvgEnumType.CIRCLE,
        strokeWidth: 1,
        stroke: IColor.BLACK,
    });
    createShape(svgConfig)
}




export const createSvgPath = (d: string, w = 40, h = 40, lockAspectRatio = true) => {
    svgConfig.type = IType.SVG
    svgConfig.w = w
    svgConfig.h = h
    svgConfig.lockAspectRatio = lockAspectRatio
    svgConfig.hasBorder = false
    svgConfig.config = new PathSvgConfig({
        fill: IColor.BLACK,
        type: SvgEnumType.PATH,
        strokeWidth: 1,
        stroke: IColor.BLACK,
        d,
        h,
        w
    });
    createShape(svgConfig)
}