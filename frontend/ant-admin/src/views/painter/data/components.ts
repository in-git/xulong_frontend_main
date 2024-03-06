import { nanoid } from 'nanoid';
import { Rect } from '../types/klass/Rect';
import { Text } from '../types/klass/Text';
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
  backgroundColor: '',
});

const getZIndex = () => {
  return Number(`${new Date().getTime()}`.slice(6, -1));
};
export const shapeMap: ShapeMap = {
  text() {
    currentStage.value.components?.push(
      new Text({
        text: 'Text',
        z: getZIndex(),
        id: nanoid(8),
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
  video: function () {
    throw new Error('Function not implemented.');
  },
  image: function () {
    throw new Error('Function not implemented.');
  },

  qrcode: function () {
    throw new Error('Function not implemented.');
  },
  barcode: function () {
    throw new Error('Function not implemented.');
  },
};
