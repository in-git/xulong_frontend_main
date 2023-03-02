import { IColor } from '@/interface/shape/IStage';

export enum SvgEnumType {
    RECT = "RECT",
    CIRCLE = "CIRCLE",
    PATH = "PATH",
}

export class SvgConfig {
    fill: IColor;
    type: SvgEnumType | null;
    strokeWidth: number;
    stroke: IColor;
    [key: string]: any
    constructor(config: SvgConfig) {
        this.fill = IColor.BLACK;
        this.type = config.type;
        this.strokeWidth = 1;
        this.stroke = IColor.BLACK
    }
}


export class PathSvgConfig extends SvgConfig {
    constructor(config: SvgConfig) {
        super(config)
        this.d = config.d;
        this.w = config.w;
        this.h = config.h
    }
}