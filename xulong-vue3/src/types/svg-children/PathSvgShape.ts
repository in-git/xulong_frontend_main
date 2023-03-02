import { SvgEnumType } from '../SvgShape';

/* 路径SVG的类型 */
export class PathSvgShape {
    d: string;
    w?: number;
    h?: number;
    type?: SvgEnumType;

    constructor(config: Partial<PathSvgShape> | string) {
        this.type = SvgEnumType.PATH
        if (typeof config == 'string') {
            this.d = config;
            return
        }
        if (!config.d) {
            console.warn("必须有path的值");
            config.d = ""
        }
        this.d = config.d;
        this.w = config.w;
        this.h = config.h;

    }
}
