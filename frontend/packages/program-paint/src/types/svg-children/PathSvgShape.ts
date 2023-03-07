import { SvgEnumType } from '../SvgShape';

/* 路径SVG的类型 */
export class PathSvgShape {
    /* 路径值 */
    d: string;
    /* 内部宽度 */
    w?: number;
    /* 内部高度 */
    h?: number;
    /* 类型 */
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
