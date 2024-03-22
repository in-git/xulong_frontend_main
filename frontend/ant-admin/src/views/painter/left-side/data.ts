import barcodePng from '../assets/barcode.png';
import imagePng from '../assets/image.png';
import qrcodePng from '../assets/qrcode.png';
import rectPng from '../assets/rect.png';
import textPng from '../assets/text.png';
import videoPng from '../assets/video.png';
import { currentStage, shapeMap } from '../data/components';
import { addToHistory } from '../data/redo';
import { DText } from '../types/klass/Text';
import type { ShapeType } from '../types/types';

interface Component {
  label: string;
  type: ShapeType;
  image: string;
}

export const createDynamicText = (text: string, fieldType: string) => {
  currentStage.value.components?.push(
    new DText({
      text,
      fieldType,
    }),
  );
};

export const createShape = (type: ShapeType) => {
  nextTick(() => {
    const createFunction = shapeMap[type];
    if (createFunction) {
      createFunction();
    }
    addToHistory(`Create ${type}`);
  });
};

export const componentList: Component[] = [
  {
    label: 'Text',
    type: 'text',
    image: textPng,
  },
  {
    label: 'Rect',
    type: 'rect',
    image: rectPng,
  },
  {
    label: 'Image',
    type: 'image',
    image: imagePng,
  },
  {
    label: 'Video',
    type: 'video',
    image: videoPng,
  },
  {
    label: 'Qrcode',
    type: 'qrcode',
    image: qrcodePng,
  },
  {
    label: 'Barcode',
    type: 'barcode',
    image: barcodePng,
  },
];
export const dynamicComponentList: Component[] = [
  {
    label: 'Image',
    type: 'd-image',
    image: imagePng,
  },
  {
    label: 'Qrcode',
    type: 'd-qrcode',
    image: qrcodePng,
  },
  {
    label: 'Barcode',
    type: 'd-barcode',
    image: barcodePng,
  },
];
