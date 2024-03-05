import type { DraggableProps } from '../types/types';

export const componentList = ref<DraggableProps[]>([]);

export const currentComponent = ref<DraggableProps>({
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
  classNameDraggable: '',
  classNameResizable: '',
  classNameDragging: '',
  classNameActive: '',
  classNameHandle: '',
  classNameResizing: '',
  show: false,
  lock: false,
  hasBorder: false,
  icon: '',
});
