import { IType } from "@/interface/shape/IShape";
import {
  createDynamicBarcode,
  createDynamicQrcode,
  createDVideo,
  createDynamicImage,
  createBarcode,
  createImage,
  createQrcode,
  createText,
  createRect,
  createVideo
} from "@/store/events/shape.create";
import {
  IconScan,
  IconQrcode,
  IconCamera,
  IconImage,
  IconFontColors,
  IconPaste
} from "@arco-design/web-vue/es/icon";
const t = translate("模板模块");
export const dynamicImageList = ref([
  {
    text: t.value["条形码"],
    icon: markRaw(IconScan),
    event() {
      createDynamicBarcode();
    }
  },
  {
    text: t.value["二维码"],
    icon: markRaw(IconQrcode),
    event() {
      createDynamicQrcode();
    }
  },
  {
    text: t.value["视频"],
    icon: markRaw(IconCamera),
    event() {
      createDVideo();
    }
  },
  {
    text: t.value["图片"],
    icon: markRaw(IconImage),
    event() {
      createDynamicImage();
    }
  }
]);
export const staticTemplateList = ref([
  {
    icon: markRaw(IconScan),
    title: t.value["条形码"],
    showIcon: false,
    type: IType.BARCODE,

    event() {
      createBarcode();
    }
  },
  {
    icon: markRaw(IconImage),
    title: t.value["图片"],
    showIcon: false,
    type: IType.IMAGE,

    event() {
      createImage();
    }
  },
  {
    icon: markRaw(IconQrcode),
    title: t.value["二维码"],
    showIcon: false,
    type: IType.QRCODE,
    event() {
      createQrcode();
    }
  },
  {
    icon: markRaw(IconFontColors),
    title: t.value["文本"],
    showIcon: false,
    type: IType.TEXT,

    event() {
      createText();
    }
  },
  {
    icon: markRaw(IconPaste),
    title: t.value["矩形"],
    showIcon: false,
    type: IType.RECT,

    event() {
      createRect();
    }
  },
  {
    title: t.value["视频"],
    icon: markRaw(IconCamera),
    type: IType.VIDEO,
    showIcon: false,

    event() {
      createVideo();
    }
  }
]);
