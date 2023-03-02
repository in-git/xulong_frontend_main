import { IColor, IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';

export type SvgChildType = PathSvgShape | LineSvgShape | RectSvgShape | null
export class SvgShape extends BaseShape {
    fill?: IColor;
    strokeWidth?: number;
    stroke?: IColor;
    child: SvgChildType
    constructor(config?: Partial<BaseShape>) {
        super(IType.SVG)
        this.fill = IColor.BLACK;
        this.strokeWidth = 1;
        this.stroke = IColor.BLACK
        this.child = null
        this.icon = "filetype-svg";
        if (!config) return
        this.setShape(config)
    }
    setSvg(config: Partial<SvgShape>) {
        this.fill = config.fill;
        this.stroke = config.stroke
        this.strokeWidth = config.strokeWidth
    }
    setShape(config: Partial<BaseShape>) {
        var _config: any = config
        var that: any = this
        for (const key in _config) {
            that[key] = _config[key]
        }
    }
    setChild(child: SvgChildType) {
        this.child = child
    }
}

export enum SvgEnumType {
    RECT = "RECT",
    CIRCLE = "CIRCLE",
    PATH = "PATH",
    LINE = "LINE"
}


/* 路径SVG的类型 */
export class PathSvgShape {
    d: string;
    w: number;
    h: number;
    type: SvgEnumType;

    constructor(config: PathSvgShape) {
        this.d = config.d;
        this.w = config.w;
        this.h = config.h;
        this.type = SvgEnumType.PATH
    }
}
/* RECT类型 */
export class RectSvgShape {
    type: SvgEnumType;
    constructor() {
        this.type = SvgEnumType.RECT
    }
}


/* 线型SVG */
export class LineSvgShape {
    x1: number;
    x2: number;
    y1: number;
    y2: number;
    type: SvgEnumType;
    constructor(config: LineSvgShape) {
        this.x1 = config.x1
        this.x2 = config.x2
        this.y1 = config.y1
        this.y2 = config.y2
        this.type = SvgEnumType.LINE
    }
}