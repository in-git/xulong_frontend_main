import { currentShape } from './shapes';
import { stageConfig } from './stage';
import { IBorderStyle, IColor, IType } from '@/interface/shape/IStage';
import { IShapeProps } from '../../interface/shape/IShape';
import { Shape } from './shape.factory';
import { ref } from 'vue';
import { deleteShapeById, moveDown, moveToBottom, moveToTop, moveUp } from '../events/shape.actions';
import { SvgConfig, SvgEnumType } from './svg.config';

/* 矩形的专属属性 */
export type RectType = {
    bgcolor: IColor,
    type: IType,
    borderColor: IColor,
    borderStyle: IBorderStyle
}

/* 需要通过方法将其居中显示 */
export let rectConfig: IShapeProps & RectType = {
    bgcolor: IColor.WHITE,
    borderColor: IColor.BLACK,
    borderStyle: IBorderStyle.SOLID,
    ...new Shape(IType.RECT),
    icon: "square"
}

/**
 * todo: 文本专有属性
 *
 * */

export type TextType = {
    text: string,
    bgcolor: IColor,
    /* 字体大小 */
    fontSize: number,
    fontFamily: string,
    /* 字体颜色 */
    textColor: IColor,
    /* 是否可编辑，初始化为true,方便用户输入 */
    edit: boolean,
    /* 行高 */
    lineHeight: number,
    /* 超出隐藏 */
    overflow: boolean,
    /* 是否换行 */
    wrap: boolean,
    /* 是否加粗 */
    bold: boolean,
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
    "",
    /* 装饰线 */
    decoration: "dashed" | "dotted" | "line-through" | "overline" | "underline" | "wavy" | "none",
    /* 倾斜 */
    fontStyle: "italic" | "normal" | "oblique",
    verticalAlign: "baseline" | "bottom" | "middle" | "sub" | "text-bottom" | "top",
}

export let textConfig: IShapeProps & TextType = {
    text: "文本输入",
    bgcolor: IColor.WHITE,
    fontSize: 12,
    textColor: IColor.BLACK,
    edit: false,
    lineHeight: 14,
    overflow: true,
    /* 公共属性 */
    wrap: false,
    fontStyle: "normal",
    decoration: "none",
    textPosition: "",
    bold: false,
    fontFamily: "微软雅黑",
    verticalAlign: "baseline",
    ...new Shape(IType.TEXT),
    icon: "fonts"
}

export type DynamicTextType = {
    keyword: string,
    prefix: string,
    suffix: string
} & IShapeProps & TextType
export const dynamicTextConfig: DynamicTextType = {
    ...textConfig,
    keyword: "",
    prefix: "",
    suffix: "",

}
/**
 * todo: SVG专有属性
 *
 * */
export interface SvgType {
    path: string,
    /* 将svg转成图片 */
    src: string,
    config?: SvgConfig
}
export let svgConfig: IShapeProps & SvgType = {
    path: "",
    src: "",
    ...new Shape(IType.SVG),
    icon: "filetype-svg",
}



/**
 * todo: canvas专有属性
 *
 * */

export interface CanvasType {

    /* 生成图片的src */
    src: string
}

export let canvasConfig: IShapeProps & CanvasType = {
    src: "",
    ...new Shape(IType.CANVAS)
}

/**
 * todo: 二维码
 *
 * */

export interface QrcodeType {

    /* 生成图片的src */
    src: string,
    qrConfig: {
        text: string,
        size: number,
        bgcolor: IColor,
        textColor: IColor,
        margin: number,
        errorCorrectionLevel: "H",
    },
    icon: string,
}
export let qrcodeConfig: IShapeProps & QrcodeType = {
    src: "",
    qrConfig: {
        text: "www.baidu.cn",
        size: 40,
        bgcolor: IColor.WHITE,
        textColor: IColor.BLACK,
        margin: 0,
        errorCorrectionLevel: "H",
    },
    ...new Shape(IType.QRCODE),
    icon: "qr-code",

}
/**
 * todo: 条形码开发
 *
 * */

export interface BarcodeType {

    /* 生成图片的src */
    src: string,
    barcodeConfig: {
        bgcolor: IColor,
        showText: boolean,
        bartext: string,
        lineColor: IColor,
        w: number,
        h: number,
        margin: number,
    },
    icon: string,
}
export let barcodeConfig: IShapeProps & BarcodeType = {
    src: "",
    barcodeConfig: {
        bgcolor: IColor.WHITE,
        showText: false,
        bartext: "text",
        lineColor: IColor.BLACK,
        w: 20,
        h: 40,
        margin: 0,
    },
    ...new Shape(IType.QRCODE),
    icon: "upc-scan",
}


/**
 * todo: 图片属性
 *
 * */

export interface ImageType {

    /* 生成图片的src */
    src: string,
    /* 缓存图片，用于展示处理图片的效果 */
    cacheSrc: string
    /* 配置项 */
    config: {
        /* 最大宽高是画布的1.2倍 */
        /* 限定最大图片宽度 */
        maxWidth: number,
        /* 限定最大图片高度 */
        maxHeigth: number,
        /* 滤镜 */
        filter?: any,
        /* 抖动 */
        keep: boolean,
        bw: boolean,
    }
}
export let imageConfig: IShapeProps & ImageType = {
    src: "",
    cacheSrc: "",
    config: {
        keep: false,
        bw: false,
        maxHeigth: stageConfig.value.w * 1.2,
        maxWidth: stageConfig.value.h * 1.2,
    },
    ...new Shape(IType.IMAGE),
    icon: "image-alt",
}



/* 组件的菜单 */
export const shapeContextmenu = ref([

    {
        title: "置顶",
        exec: () => {
            moveToTop(currentShape.value.z)
        },
        icon: "arrow-up-square",
    },
    {
        title: "置底",
        exec: () => {
            moveToBottom(currentShape.value.z)
        },
        icon: "arrow-down-square",
    },
    {
        title: "上移一层",
        exec: () => {
            moveUp(currentShape.value.z)
        },
        icon: "arrow-bar-up",
    },
    {
        title: "下移一层",
        exec: () => {
            moveDown(currentShape.value.z)
        },
        icon: "arrow-bar-down",
    },
    {
        title: "删除",
        exec: () => {
            deleteShapeById(currentShape.value.id)
        },
        icon: "trash",
    },
])