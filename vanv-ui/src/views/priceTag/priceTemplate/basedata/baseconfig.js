
/* draggable插件 */
export const baseConfig = {
    disableUserSelect: false,
    x: 0,
    y: 0,
    /* 是否被激活 */
    active: false,
    // 是否禁止拖拽
    draggable: true,
    // 是否禁止改变大小
    resizable: false,
    // zIndex
    z: 0,
    handles: ['tl', 'tm', 'tr', 'mr', 'br', 'bm', 'bl', 'ml'],
    /* 拖拽偏移 */
    grid: [1, 1],
    minHeight: 14,
    minWidth: 20,
    id: new Date().getTime() + "",
    /* 是否显示 */
    show: true,
    /* 放大 */
    scale: [1, 1],
    maxWidth: undefined,
    maxHeight: undefined,
}

/* ************** */
/* 和动态文字共享变量 */
/* ************** */
export const textConfig = {
    src: require("../image/text.svg"),
    show: true,
    text: "文字",
    config: {
        /* 基础配置,重复则覆盖这些属性 */
        ...baseConfig,
        width: "普通文字".length * 16,
        height: 20,
        class: "text",
        desc: "文字",
        /* 默认字体 */
        text: "普通文字",
        /* 最小拉伸高度 */
        textColor: "black",
        bgcolor: "bg-white",
        /* flex 对齐属性 */
        textPosition: "justify-content-center",
        /* 字体大小 */
        fontSize: 12,
        /* 字体 */
        fontFamily: "普通文字",
        bold: "thin",
        editable: false,
        wrap: "nowrap",
        decoration: "none"
    },
}

/* ******* */
/* 图形列表 */
/* ******* */
export const shapeList = [

]
export const staticShape = [
    /* 矩形 */
    {
        src: require("../image/rect.svg"),
        text: "矩形",
        show: true,
        config: {
            ...baseConfig,
            width: 30,
            height: 30,
            /* 非常重要，作为唯一ID */
            class: "rect",
            /* 是否允许编辑 */
            editable: false,
            desc: "矩形",
            text: "",
            bgcolor: "white",
            textColor: "black",
            // 对齐的类
            textPosition: "",
            id: "",
            borderWidth: 1,
            borderStyle: "solid",
            borderColor: "black",
            borderRadius: 0,
            minWidth: 1,
            minHeight: 1,
        },
    },
    textConfig,
    {
        src: require("../image/line.svg"),
        text: "直线",
        show: true,
        config: {
            ...baseConfig,
            handles: ['mr', 'ml'],
            width: 40,
            height: 2,
            class: "line",
            desc: "线",
            bgcolor: "black",
            minHeight: 2,
            minWidth: 40,
            maxHeight: 10
        }
    },
    /* 星形 */
    {
        src: require("../image/star.svg"),
        text: "星形",
        show: true,
        config: {
            ...baseConfig,
            width: 40,
            height: 40,
            class: "star",
            desc: "线",
            bgcolor: "black",
            minHeight: 40,
            minWidth: 40,
            lockAspectRatio: true,
            /* svg专有属性 */
            stroke: "#000",
            fill: "#fff",
            /* svg专有属性-end */
        }
    },
    /* 圆形 */
    {
        src: require("../image/circle.svg"),
        text: "圆形",
        show: true,
        config: {
            ...baseConfig,
            /* svg专有属性 */
            stroke: "black",
            fill: "white",
            /* svg专有属性-end */
            width: 40,
            height: 40,
            class: "circle",
            desc: "圆形",
            bgcolor: "black",
            minHeight: 40,
            minWidth: 40,
            lockAspectRatio: true,
        }
    },
    /* 心形 */
    {
        src: require("../image/heart.svg"),
        text: "心形",
        show: true,
        config: {
            ...baseConfig,
            /* svg专有属性 */
            stroke: "black",
            fill: "#fff",
            /* svg专有属性-end */
            width: 40,
            height: 40,
            class: "heart",
            desc: "心形",
            bgcolor: "black",
            minHeight: 40,
            minWidth: 40,
            lockAspectRatio: true,
        }
    },
    /* 三角形 */
    {
        src: require("../image/triangle.svg"),

        text: "三角形",
        show: true,
        config: {
            ...baseConfig,
            /* svg专有属性 */
            stroke: "black",
            fill: "#fff",
            /* svg专有属性-end */
            width: 40,
            height: 40,
            class: "triangle",
            desc: "三角形",
            bgcolor: "black",
            minHeight: 40,
            minWidth: 40,
            lockAspectRatio: true,
        }
    },
]
export const dynamicShape = [
    /* 图片 */
    {
        src: require("../image/image.svg"),
        text: "图片",
        show: true,
        config: {
            ...baseConfig,
            width: 50,
            height: 50,
            class: "image",
            src: "",
            desc: "图片",
            /* 模式 */
            mode: "local",
            /* 商品图片地址 */
            goodsImageSrc: "",
            /* 模式类型，local：本地， goodsImage：用户上传的商品*/
            modeType: ['local', 'goodsImage'],
            minWidth: 50,
            minHeight: 50,
        },
    },
    /* 二维码 */
    {
        src: require("../image/qrcode.svg"),
        text: "二维码",
        show: true,
        config: {
            ...baseConfig,
            width: 50,
            height: 50,
            class: "qrcode",
            desc: "二维码",
            src: require("../image/qrcode.svg"),
            lockAspectRatio: true,
            qrConfig: {
                text: "",
                size: 50,
                background: "#ffffff",
                foreground: "#000000",
                margin: 0,
                errorCorrectionLevel: "H",
            }
        },
    },
    /* 条形码 */
    {
        src: require("../image/barcode.svg"),
        text: "条形码",
        show: true,
        config: {
            ...baseConfig,
            width: 120,
            height: 40,
            class: "barcode",
            desc: "条形码",
            src: require("../image/barcode.svg"),
            minHeight: 40,
            minWidth: 80,
            barcodeConfig: {
                bgcolor: "white",
                showText: false,
                bartext: "",
                lineColor: "black",
                width: 2,
                height: 40,
                maring: 0,
            },
        },
    },
]
/* ************** */
/*  价签颜色数组   */
/* ************** */
export const tagColorMap = [
    {
        key: "黑白",
        value: "black",
        label: "黑白"
    },
    {
        key: "黑白黄",
        value: "white",
        label: "黑白"
    },
    {
        key: "黑白红",
        value: "red"
    },
]

/************
   1.字体
*************/

export const fontFamily = [
    {
        label: "普通字体",
        value: ""
    },
    {
        label: "zfull",
        value: "zfull"
    },

]

/* 通用颜色数组 */
export const colorList = [
    {
        label: "红",
        value: "red"
    },
    {
        label: "黑",
        value: "black"
    },
    {
        label: "白",
        value: "white"
    },
    {
        label: "透明",
        value: "transparent"
    },
]