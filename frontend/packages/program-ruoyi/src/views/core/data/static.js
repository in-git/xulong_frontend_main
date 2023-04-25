export default [
  {
    src: require('../image/rect.svg'),
    text: '矩形',
    show: true,
    /* config下面的属性会上传到后端 */
    /* 私有属性,与公共属性冲突时,使用当前属性 */
    config: {
      /* 宽度 */
      w: 30,
      /* 高度 */
      h: 30,
      /* 类名,用于区分矩形和其他图形 */
      type: 'rect',
      /* 是否允许编辑 */
      editable: false,
      /* 描述信息 */
      desc: '矩形',
      /* 矩形里面的文本 */
      text: '',
      /* 背景颜色 */
      bgcolor: 'transparent',
      /* 文本颜色 */
      textColor: 'black',
      // 对齐的类,九宫格
      textPosition: '',
      /* 边框宽度 */
      borderWidth: 1,
      /* 边框样式 */
      borderStyle: 'solid',
      /* 边框颜色 */
      borderColor: 'black',
      /* 边框圆角 */
      borderRadius: 0,
      /* 最小宽度 */
      minWidth: 1,
      /* 最小高度 */
      minHeight: 1,
      /* 快捷键 */
      shortcutKey: 'Q',
      /* 矩形相关的类 */
      rectClass: '',
      /* 是否拥有边框 */
      hasBorder: true
    }
  },
  /* 文字 */
  {
    src: require('../image/text.svg'),
    show: true,
    text: '文字',
    config: {
      /* 宽度 */
      w: 50,
      /* 高度 */
      h: 16,
      /* 类名,用于区分文字和其他图形 */
      type: 'text',
      /* 描述信息 */
      desc: '文字',
      /* 文本 */
      text: 'text',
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
      fontStyle: 'normal'
    }
  },
  /* 图片 */
  {
    src: require('../image/image-static.svg'),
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
      type: 'image',
      /* 图片真实地址 */
      src: '',
      /* 描述信息 */
      desc: '图片',
      /*
       模式
       true:处理完成后,显示canvas
       false:初始状态
      */
      mode: false,
      /* 商品图片地址 */
      goodsImageSrc: '',
      /* 最小宽度 */
      minWidth: 10,
      /* 最小高度 */
      minHeight: 10,
      /* 快捷键 */
      shortcutKey: '',
      /* 是否具有边框 */
      hasBorder: false,
      /* 算法处理后的图片,true:处理,false:不处理 */
      keep: true
    }
  },
  /* 图片 */
  {
    src: require('../image/video-static.svg'),
    text: '视频',
    show: true,
    /* config下面的属性会上传到后端 */
    /* 私有属性,与公共属性冲突时,使用当前属性 */
    config: {
      /* 宽度 */
      w: 80,
      /* 高度 */
      h: 40,
      /* 类名,用于区分图片和其他图形 */
      type: 'video',
      /* 图片真实地址 */
      src: '',
      /* 描述信息 */
      desc: '视频',
      /* 最小宽度 */
      minWidth: 60,
      /* 最小高度 */
      minHeight: 10,
      /* 快捷键 */
      shortcutKey: '',
      /* 是否具有边框 */
      hasBorder: false,
    }
  },
  /* 二维码 */
  {
    src: require('../image/qrcode-stactic.svg'),
    text: '二维码',
    show: true,
    /* config下面的属性会上传到后端 */
    /* 图片私有属性,与公共属性冲突时,使用当前属性 */
    config: {
      /* 宽度 */
      w: 50,
      /* 高度 */
      h: 50,
      /* 类名,用于区分二维码和其他图形 */
      type: 'qrcode',
      desc: '二维码',
      /* 二维码图片 */
      src: require('../image/qrcode.svg'),
      /* 锁定缩放大小 */
      lockAspectRatio: true,
      shortcutKey: '' /* 快捷键 */,
      /* 是否具有边框 */
      hasBorder: false,
      /* 生成的预览图 */
      preview: '',
      /* 二维码相关配置 */
      qrConfig: {
        text: 'www.baidu.cn',
        size: 50,
        bgcolor: 'white',
        textColor: 'black',
        margin: 0,
        errorCorrectionLevel: 'H'
      }
    }
  },
  /* 条形码 */
  {
    src: require('../image/barcode-static.svg'),
    text: '条形码',
    show: true,
    config: {
      /* 宽度 */
      w: 120,
      /* 高度 */
      h: 20,
      /* 类名,用于区分条形码和其他图形 */
      type: 'barcode',
      /* 描述信息 */
      desc: '条形码',
      /* base64图片 */
      src: require('../image/barcode.svg'),
      /* 最小高度 */
      minHeight: 4,
      /* 最小宽度 */
      minWidth: 80,
      shortcutKey: '' /* 快捷键 */,
      /* 是否具有边框 */
      hasBorder: false,
      /* 预览图 */
      preivew: '',
      /* 条形码相关配置 */
      barcodeConfig: {
        bgcolor: 'white',
        showText: false,
        bartext: 'text',
        lineColor: 'black',
        w: 20,
        h: 40,
        margin: 0
      }
    }
  }
]
