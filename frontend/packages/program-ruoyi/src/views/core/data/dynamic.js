export default [
  {
    src: require('../image/image.svg'),
    text: '图片',
    show: true,
    /* config下面的属性会上传到后端 */
    /* 私有属性,与公共属性冲突时,使用当前属性 */
    config: {
      /* 宽度 */
      w: 80,
      /* 高度 */
      h: 80,
      /* 类名,用于区分图片和其他图形 */
      type: 'd-image',
      src: '',
      /* 描述信息 */
      desc: '图片',
      /* 模式 */
      mode: 'local',
      /* 商品图片地址 */
      goodsImageSrc: '',
      /* 模式类型，local：本地， goodsImage：用户上传的商品*/
      modeType: ['local', 'goodsImage'],
      /* 最小宽度 */
      minWidth: 50,
      /* 最小高度 */
      minHeight: 50,
      /* 快捷键 */
      shortcutKey: '',
      /* 是否具有边框 */
      hasBorder: false,
      /* 是否抖动 */
      keep: true
    }
  },
  /* 二维码 */
  {
    src: require('../image/qrcode.svg'),
    text: '二维码',
    show: true,
    /* config下面的属性会上传到后端 */
    /* 图片私有属性,与公共属性冲突时,使用当前属性 */
    config: {
      /* 宽度 */
      w: 80,
      /* 高度 */
      h: 80,
      /* 类名,用于区分二维码和其他图形 */
      type: 'd-qrcode',
      desc: '二维码',
      /* 二维码图片 */
      src: require('../image/qrcode.svg'),
      handles: ['tl', 'tr', 'br', 'bl'],
      /* 锁定缩放大小 */
      lockAspectRatio: true,
      /* 快捷键 */
      shortcutKey: '',
      /* 是否具有边框 */
      hasBorder: false,
      /* 二维码相关配置 */
      qrConfig: {
        text: 'www.baidu.cn',
        size: 80,
        bgcolor: 'white',
        textColor: 'black',
        margin: 0,
        errorCorrectionLevel: 'H'
      }
    }
  },
  /* 条形码 */
  {
    src: require('../image/barcode.svg'),
    text: '条形码',
    show: true,
    config: {
      /* 宽度 */
      w: 120,
      /* 高度 */
      h: 4,
      /* 类名,用于区分条形码和其他图形 */
      type: 'd-barcode',
      /* 描述信息 */
      desc: '条形码',
      /* base64图片 */
      src: require('../image/barcode.svg'),
      /* 最小高度 */
      minHeight: 40,
      /* 最小宽度 */
      minWidth: 80,
      shortcutKey: '' /* 快捷键 */,
      /* 是否具有边框 */
      hasBorder: false,
      /* 条形码相关配置 */
      barcodeConfig: {
        bgcolor: 'white',
        showText: false,
        bartext: '',
        lineColor: 'black',
        w: 2,
        h: 40,
        maring: 0
      }
    }
  }
]
export const dtext = {
  src: require('../image/text.svg'),
  show: true,
  text: '文字',
  config: {
    /* 宽度 */
    w: 70,
    /* 高度 */
    h: 16,
    /* 类名,用于区分文字和其他图形 */
    type: 'd-text',
    /* 描述信息 */
    desc: '文字',
    /* 文本 */
    text: '普通文本',
    /* 最小拉伸高度 */
    textColor: 'black',
    /* 背景颜色 */
    bgcolor: 'transparent',
    /* flex 对齐属性 */
    textPosition: 'flex-q',
    /* 字体大小 */
    fontSize: 12,
    /* 字体 */
    fontFamily: '微软雅黑',
    /* 字体粗细 */
    bold: false,
    /* 是否允许编辑 */
    editable: false,
    /* 是否禁止换行 */
    wrap: false,
    /* 装饰线样式 */
    decoration: null,
    /* 快捷键 */
    shortcutKey: 'W',
    /* 是否有外边框 */
    hasBorder: false,
    /* 字体倾斜 */
    fontStyle: null,
    fieldCode: '',
    fieldId: '',
    fieldName: '',
    remark: ''
  }
}
