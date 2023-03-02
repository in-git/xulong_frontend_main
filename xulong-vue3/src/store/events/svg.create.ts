import { SvgShape } from '@/types/SvgShape';
import { LineSvgConfig } from './../static/svg.config';
import { IColor, IType } from '@/interface/shape/IStage'
import { SvgConfig, SvgEnumType } from '../static/svg.config'
import { createShape } from './shape.create'
import { star } from '../static/svg.path';
import { RectSvgShape } from '@/types/svg-children/RectSvgShape';
import { CircleSvgShape } from '@/types/svg-children/CircleSvgShape';
import { PathSvgShape } from '@/types/svg-children/PathSvgShape';

export const createSvgRect = () => {
    var svgConfig = new SvgShape({
        lockAspectRatio: false,
        hasBorder: false,
    })
    svgConfig.setSvg({
        fill: IColor.WHITE,
        strokeWidth: 1,
        stroke: IColor.BLACK
    })
    var rect = new RectSvgShape()
    svgConfig.setChild(rect)
    createShape(svgConfig)
}

export const createSvgCircle = () => {
    var svgConfig = new SvgShape({
        lockAspectRatio: true,
        hasBorder: false,
        w: 30,
        h: 30,
    })
    svgConfig.setSvg({
        fill: IColor.WHITE,
        stroke: IColor.BLACK
    })
    var circle = new CircleSvgShape(svgConfig.w)
    svgConfig.setChild(circle)
    createShape(svgConfig)
}



/*
todo:
    child:内部SVG的属性
    后面的参数均为配置父容器的属性
*/
export const createSvgPath = (child: PathSvgShape | string, w = 30, h = 30, lockAspectRatio = true) => {
    var svgConfig = new SvgShape({
        lockAspectRatio,
        w,
        h
    })

    var pathSvg = new PathSvgShape(child)
    svgConfig.setChild(pathSvg)
    console.log(svgConfig);

    createShape(svgConfig)
}