import barcodePng from '../assets/barcode.png';
import imagePng from '../assets/image.png';
import qrcodePng from '../assets/qrcode.png';
import rectPng from '../assets/rect.png';
import textPng from '../assets/text.png';
import videoPng from '../assets/video.png';
import { screenList, shapeMap } from '../data/components';
import { addToHistory } from '../data/redo';
import type { ShapeType } from '../types/types';

interface Component {
  label: string;
  value: ShapeType;
  type: ShapeType;
  image: string;
}

export const createShape = (item: Component) => {
  const createFunction = shapeMap[item.type];
  if (createFunction) {
    createFunction();
  }
  addToHistory(screenList.value, `Create ${item.type}`);
};

export const componentList: Component[] = [
  {
    label: 'Text',
    value: 'text',
    type: 'text',
    image: textPng,
  },
  {
    label: 'Rect',
    value: 'rect',
    type: 'rect',
    image: rectPng,
  },
  {
    label: 'Image',
    value: 'image',
    type: 'image',
    image: imagePng,
  },
  {
    label: 'Video',
    value: 'video',
    type: 'video',
    image: videoPng,
  },
  {
    label: 'Qrcode',
    value: 'qrcode',
    type: 'qrcode',
    image: qrcodePng,
  },
  {
    label: 'Barcode',
    type: 'barcode',
    value: 'barcode',
    image: barcodePng,
  },
];
