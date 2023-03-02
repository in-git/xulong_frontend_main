import { SvgEnumType } from '../SvgShape';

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
