import { SvgEnumType } from '../SvgShape';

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