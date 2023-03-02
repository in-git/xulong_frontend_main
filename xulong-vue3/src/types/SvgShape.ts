import { IColor, IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';
import { LineSvgShape } from './svg-children/LineSvgShape';
import { PathSvgShape } from './svg-children/PathSvgShape';
import { RectSvgShape } from './svg-children/RectSvgShape';

export enum SvgEnumType {
    RECT = "RECT",
    CIRCLE = "CIRCLE",
    PATH = "PATH",
    LINE = "LINE"
}

export type SvgChildType = PathSvgShape | LineSvgShape | RectSvgShape | null
export class SvgShape extends BaseShape {
    fill?: IColor;
    strokeWidth?: number;
    stroke?: IColor;
    child: SvgChildType
    constructor(config?: Partial<BaseShape>) {
        super(IType.SVG)
        this.lockAspectRatio = true
        this.hasBorder = false
        this.fill = IColor.BLACK;
        this.strokeWidth = 1;
        this.stroke = IColor.BLACK
        this.child = null
        this.icon = "filetype-svg";
        if (!config) return
        this.setShape(config)
    }

    /* 设置填充颜色 */
    setSvg(config: Partial<SvgShape>) {
        this.fill = config.fill;
        this.stroke = config.stroke
        this.strokeWidth = config.strokeWidth
    }
    /* 设置外边框的样式 */
    setShape(config: Partial<BaseShape>) {
        var _config: any = config
        var that: any = this
        for (const key in _config) {
            that[key] = _config[key]
        }
    }
    /* 设置子元素的属性 */
    setChild(child: SvgChildType) {
        this.child = child
    }
}




