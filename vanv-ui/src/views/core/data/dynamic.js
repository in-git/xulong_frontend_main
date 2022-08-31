import baseConfig from "./base";
export default [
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
      modeType: ["local", "goodsImage"],
      minWidth: 50,
      minHeight: 50,
      shortcutKey: "" /* 快捷键 */,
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
      shortcutKey: "" /* 快捷键 */,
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
      ...baseConfig,
      width: 120,
      height: 40,
      class: "barcode",
      desc: "条形码",
      src: require("../image/barcode.svg"),
      minHeight: 40,
      minWidth: 80,
      shortcutKey: "" /* 快捷键 */,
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
];
