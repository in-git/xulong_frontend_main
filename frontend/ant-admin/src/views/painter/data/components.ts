import {
  previewBarCode,
  previewQrCode,
  type BarcodeParams,
  type QrcodeParams,
} from '@/api/utils/image';
import { COLOR } from '../types/enum';
import { Barcode, DBarcode } from '../types/klass/Barcode';
import { DImageShape, ImageShape } from '../types/klass/Image';
import { DQrcode, Qrcode } from '../types/klass/Qrcode';
import { Rect } from '../types/klass/Rect';
import { DText, Text } from '../types/klass/Text';
import { Video } from '../types/klass/Video';
import type { DraggableProps, ShapeType } from '../types/types';

type ShapeMap = {
  [key in ShapeType]: () => any;
};

export const copied = ref<DraggableProps[]>([]);

export const screenList = ref<DraggableProps[]>([]);

export const currentComponent = ref<DraggableProps>();

export const currentStage = ref<DraggableProps>({
  id: '',
  w: 200,
  h: 200,
  x: 0,
  y: 0,
  z: 0,
  axis: 'both',
  grid: [1, 1],
  disableUserSelect: false,
  preventDeactivation: false,
  minWidth: 0,
  minHeight: 0,
  active: false,
  draggable: false,
  lockAspectRatio: false,
  resizable: false,
  parent: false,
  handles: [],
  show: false,
  lock: false,
  hasBorder: false,
  icon: '',
  handlesType: 'borders',
  handlesBorder: '',
  showGrid: false,
  disabled: false,
  gridColor: '',
  components: [],
  backgroundColor: COLOR.WHITE,
  parentId: '',
});

export const getZIndex = () => {
  return currentStage.value.components?.length || 1;
};
export const shapeMap: ShapeMap = {
  text() {
    currentStage.value.components?.push(
      new Text({
        text: 'Text',
        edit: false,
      }),
    );
  },
  rect() {
    currentStage.value.components?.push(
      new Rect({
        w: 80,
        h: 40,
      }),
    );
  },
  async qrcode() {
    const query: QrcodeParams = {
      text: 'ESL_SYSTEM',
      size: 80,
      bgcolor: COLOR.WHITE,
      textColor: COLOR.BLACK,
      margin: 0,
    };
    const { data } = await previewQrCode(query);

    currentStage.value.components?.push(
      new Qrcode({
        w: 80,
        h: 80,
        src: data.data,
        ...query,
      }),
    );
  },
  video() {
    currentStage.value.components?.push(
      new Video({
        w: 140,
        h: 60,
      }),
    );
  },
  image() {
    currentStage.value.components?.push(
      new ImageShape({
        w: 60,
        h: 60,
      }),
    );
  },
  async barcode() {
    let query: BarcodeParams = {
      bgcolor: 'white',
      showText: false,
      text: '1000',
      textColor: 'black',
      margin: 0,
      h: 40,
      w: 120,
    };

    const { data } = await previewBarCode(query);
    const image = new Image();
    image.src = data.data || '';
    image.onload = () => {
      currentStage.value.components?.push(
        new Barcode({
          src: data.data,
          ...query,
          w: image.width || 120 + 1,
          h: image.height || 40 + 1,
        }),
      );
    };
  },
  'd-qrcode'() {
    currentStage.value.components?.push(
      new DQrcode({
        w: 80,
        h: 80,
        size: 80,
      }),
    );
  },
  'd-text'() {
    currentStage.value.components?.push(new DText());
  },
  'd-barcode'() {
    currentStage.value.components?.push(
      new DBarcode({
        w: 120,
        h: 30,
      }),
    );
  },
  'd-image'() {
    currentStage.value.components?.push(
      new DImageShape({
        w: 60,
        h: 60,
      }),
    );
  },
};
