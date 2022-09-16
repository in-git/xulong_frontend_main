export default [
  {
    src: require("../image/image.svg"),
    text: "图片",
    show: true,
    /* config下面的属性会上传到后端 */
    /* 私有属性,与公共属性冲突时,使用当前属性 */
    config: {
      /* 宽度 */
      w: 100,
      /* 高度 */
      h: 100,
      /* 类名,用于区分图片和其他图形 */
      class: "dimage",
      src: "",
      /* 描述信息 */
      desc: "图片",
      /* 模式 */
      mode: "local",
      /* 商品图片地址 */
      goodsImageSrc: "",
      /* 模式类型，local：本地， goodsImage：用户上传的商品*/
      modeType: ["local", "goodsImage"],
      /* 最小宽度 */
      minWidth: 50,
      /* 最小高度 */
      minHeight: 50,
      /* 快捷键 */
      shortcutKey: "",
      /* 是否具有边框 */
      hasBorder: false,
    },
  },
  /* 二维码 */
  {
    src: require("../image/qrcode.svg"),
    text: "二维码",
    show: true,
    /* config下面的属性会上传到后端 */
    /* 图片私有属性,与公共属性冲突时,使用当前属性 */
    config: {
      /* 宽度 */
      w: 100,
      /* 高度 */
      h: 100,
      /* 类名,用于区分二维码和其他图形 */
      class: "dqrcode",
      desc: "二维码",
      /* 二维码图片 */
      src: require("../image/qrcode.svg"),
      /* 锁定缩放大小 */
      lockAspectRatio: true,
      shortcutKey: "" /* 快捷键 */,
      /* 是否具有边框 */
      hasBorder: false,
      /* 二维码相关配置 */
      qrConfig: {
        text: "",
        size: 50,
        background: "#ffffff",
        foreground: "#000000",
        margin: 0,
        errorCorrectionLevel: "H",
      },
    },
  },
  /* 条形码 */
  {
    src: require("../image/barcode.svg"),
    text: "条形码",
    show: true,
    config: {
      /* 宽度 */
      w: 120,
      /* 高度 */
      h: 40,
      /* 类名,用于区分条形码和其他图形 */
      class: "dbarcode",
      /* 描述信息 */
      desc: "条形码",
      /* base64图片 */
      src: require("../image/barcode.svg"),
      /* 最小高度 */
      minHeight: 40,
      /* 最小宽度 */
      minWidth: 80,
      shortcutKey: "" /* 快捷键 */,
      /* 是否具有边框 */
      hasBorder: false,
      /* 条形码相关配置 */
      barcodeConfig: {
        bgcolor: "white",
        showText: false,
        bartext: "",
        lineColor: "black",
        w: 2,
        h: 40,
        maring: 0,
      },
    },
  },
];
