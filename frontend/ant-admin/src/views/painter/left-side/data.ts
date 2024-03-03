import barcodePng from '../assets/barcode.png';
import imagePng from '../assets/image.png';
import qrcodePng from '../assets/qrcode.png';
import rectPng from '../assets/rect.png';
import textPng from '../assets/text.png';
import videoPng from '../assets/video.png';

export const componentList = [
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
