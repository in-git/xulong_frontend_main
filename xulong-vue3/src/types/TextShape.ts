import { IColor, IType } from '@/interface/shape/IStage';
import { BaseShape } from './BaseShape';
export class TextShape extends BaseShape {
    text: string
    bgcolor: IColor
    /* 字体大小 */
    fontSize: number
    fontFamily: string
    /* 字体颜色 */
    textColor: IColor
    /* 是否可编辑，初始化为true方便用户输入 */
    edit: boolean
    /* 行高 */
    lineHeight: number
    /* 超出隐藏 */
    overflow: boolean
    /* 是否换行 */
    wrap: boolean
    /* 是否加粗 */
    bold: boolean
    /* 文本位置 */
    textPosition:
        "flex-q" |
        "flex-s" |
        "flex-w" |
        "flex-e" |
        "flex-a" |
        "flex-s" |
        "flex-d" |
        "flex-z" |
        "flex-x" |
        "flex-c" |
        ""
    /* 装饰线 */
    decoration: "dashed" | "dotted" | "line-through" | "overline" | "underline" | "wavy" | "none"
    /* 倾斜 */
    fontStyle: "italic" | "normal" | "oblique"
    verticalAlign: "baseline" | "bottom" | "middle" | "sub" | "text-bottom" | "top"
    constructor() {
        super(IType.TEXT);
        this.text = "文本输入"
        this.bgcolor = IColor.WHITE
        this.fontSize = 12
        this.textColor = IColor.BLACK
        this.edit = false
        this.lineHeight = 14
        this.overflow = true
        this.wrap = false
        this.fontStyle = "normal"
        this.decoration = "none"
        this.textPosition = ""
        this.bold = false
        this.fontFamily = "微软雅黑"
        this.verticalAlign = "baseline"
        this.icon = "fonts"
    }
}

export class DynamicText extends TextShape {
    keyword: string;
    prefix: string;
    suffix: string;
    constructor() {
        super();
        this.type = IType.DTEXT
        this.keyword = ""
        this.prefix = ""
        this.suffix = ""
    }
}