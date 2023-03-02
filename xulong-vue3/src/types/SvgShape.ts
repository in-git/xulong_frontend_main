import { IColor, IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';
export class SvgShape extends BaseShape {
    fill: IColor;
    strokeWidth: number;
    stroke: IColor;
    config: PathSvgShape | LineSvgShape | null
    constructor(config: PathSvgShape | LineSvgShape) {
        super(IType.SVG)
        this.fill = IColor.BLACK;
        this.strokeWidth = 1;
        this.stroke = IColor.BLACK
        this.config = config
    }
}

export enum SvgEnumType {
    RECT = "RECT",
    CIRCLE = "CIRCLE",
    PATH = "PATH",
    LINE = "LINE"
}



export class PathSvgShape {
    d: string;
    w: number;
    h: number;
    constructor(config: PathSvgShape) {
        this.d = config.d;
        this.w = config.w;
        this.h = config.h
    }
}

export class LineSvgShape {
    x1: number;
    x2: number;
    y1: number;
    y2: number;
    constructor(config: LineSvgShape) {
        this.x1 = config.x1
        this.x2 = config.x2
        this.y1 = config.y1
        this.y2 = config.y2
    }
}