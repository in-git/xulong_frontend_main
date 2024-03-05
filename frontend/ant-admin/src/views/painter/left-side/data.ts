import barcodePng from '../assets/barcode.png';
import imagePng from '../assets/image.png';
import qrcodePng from '../assets/qrcode.png';
import rectPng from '../assets/rect.png';
import textPng from '../assets/text.png';
import videoPng from '../assets/video.png';
import { Shape } from '../create-painter/data';
import { currentComponent, screenList } from '../data/components';
import type { ShapeType } from '../types/types';

interface Component {
  label: string;
  value: ShapeType;
  image: string;
}

export const select = (item: Component) => {
  console.log(screenList.value, currentComponent.value);
  currentComponent.value.components?.push(
    new Shape({
      w: 80,
      h: 24,
      text: 'Text',
      type: item.value,
    }),
  );
};
export const componentList: Component[] = [
  {
    label: 'Text',
    value: 'text',
    image: textPng,
  },
  {
    label: 'Rect',
    value: 'rect',
    image: rectPng,
  },
  {
    label: 'Image',
    value: 'image',
    image: imagePng,
  },
  {
    label: 'Video',
    value: 'video',
    image: videoPng,
  },
  {
    label: 'Qrcode',
    value: 'qrcode',
    image: qrcodePng,
  },
  {
    label: 'Barcode',
    value: 'barcode',
    image: barcodePng,
  },
];
