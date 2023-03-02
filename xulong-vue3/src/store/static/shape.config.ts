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