import barcodePng from '../assets/barcode.png';
import imagePng from '../assets/image.png';
import qrcodePng from '../assets/qrcode.png';
import rectPng from '../assets/rect.png';
import textPng from '../assets/text.png';
import videoPng from '../assets/video.png';
import { Shape } from '../create-painter/data';
import { currentComponent } from '../data/components';

interface Component {
  label: string;
  value: string;
  image: string;
}

export const select = (item: Component) => {
  console.log(currentComponent.value);

  currentComponent.value.components?.push(
    new Shape({
      w: 20,
      h: 20,
      text: 'Text',
      type: 'text',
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
