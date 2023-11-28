import { IShapeProps } from '@/interface/shape/IShape';
import { nanoid } from 'nanoid';
import { IType } from '@/interface/shape/IStage';
import { getTextDomRect } from '@/utils/dom.utils';
// eslint-disable-next-line import/no-cycle
import { previewBarCode, previewQrCode } from '@/api/service/utils';
import { DQrcode, Qrcode } from '@/types/Qrcode';
import { Barcode, DBarcode } from '@/types/Barcode';
import { DynamicText, TextShape } from '@/types/TextShape';
import { DImageShape, ImageShape } from '@/types/ImageShape';
import { RectShape } from '@/types/RectShape';
import { addShape, getMaxIndex } from './shape.actions';
import { currentStage, stageConfig } from '../../data/bus/stage';

import { VideoShape } from '../../types/VideoShape';

/* 创建公共类型 */
export const createShape = (config: IShapeProps) => {
  config.x = Math.round(currentStage.value.w / 2 - config.w / 2);
  config.y = Math.round(currentStage.value.h / 2 - config.h / 2);
  config.id = nanoid();
  config.z = getMaxIndex() + 1;
  addShape(JSON.parse(JSON.stringify(config)));
};

/**
 * 注释: 创建一个矩形
 *
 * */
export const createRect = () => {
  createShape(new RectShape());
};

/* 创建文本类型 */
export const createText = () => {
  const textConfig = new TextShape();

  textConfig.w = 80;
  textConfig.h = 30;
  // var rect = getTextDomRect(textConfig);
  // textConfig.w = Math.round(rect.width);
  // textConfig.h = Math.round(rect.height);
  textConfig.text = 'text';
  createShape(textConfig);
};

/* 创建qrcode类型 */

export const createQrcode = async () => {
  const qrconfig = new Qrcode();

  const qrcode = await previewQrCode({
    text: qrconfig.text,
    /* 二维码的大小 */
    size: qrconfig.size,
    bgcolor: qrconfig.bgcolor,
    textColor: qrconfig.textColor,
    margin: qrconfig.margin,
  });
  if (qrcode.code === 200) {
    qrconfig.src = qrcode.data;
    createShape(qrconfig);
  }
};

/* 创建动态qrcode类型 */

export const createDynamicQrcode = async () => {
  const qrconfig = new DQrcode();
  createShape(qrconfig);
};

/* 创建barcode类型 */

export const createBarcode = async () => {
  const barcode = new Barcode();
  const qrcode = await previewBarCode({
    bgcolor: barcode.bgcolor,
    showText: barcode.showText,
    text: barcode.text,
    textColor: barcode.textColor,
    w: barcode.w,
    h: barcode.h,
    margin: barcode.margin,
  });
  if (qrcode.code === 200) {
    barcode.src = qrcode.data;
    createShape(barcode);
  }
};

/* 创建动态barcode类型 */

export const createDynamicBarcode = () => {
  const barcode = new DBarcode();
  createShape(barcode);
};
/* 创建图片类型 */

export const createImage = async (src?: string) => {
  const imageConfig = new ImageShape();
  if (src) {
    imageConfig.src = src;
    imageConfig.cacheSrc = src;
  }
  createShape(imageConfig);
  return imageConfig;
};
/* 创建动态图片类型 */

export const createDynamicImage = async (src?: string) => {
  const imageConfig = new DImageShape();
  createShape(imageConfig);
  return imageConfig;
};

/* 创建动态文字 */

export const createDynamicText = async (
  text: string,
  fieldCode: string,
  fieldId: string,
  fieldType: 0 | 1 | 2
) => {
  const config = new DynamicText();
  config.type = IType.DTEXT;
  config.text = text;
  config.fieldId = fieldId;
  config.fieldCode = fieldCode;

  config.fieldType = fieldType;
  const rect = getTextDomRect(config);
  config.w = parseInt(`${rect.width}`, 10);
  config.h = parseInt(`${rect.height}`, 10);
  config.lineHeight = rect.height;
  createShape(config);
};

export const createVideo = () => {
  const config = new VideoShape();

  createShape(config);
};
