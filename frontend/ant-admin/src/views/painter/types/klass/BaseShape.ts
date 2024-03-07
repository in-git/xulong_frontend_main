import { nanoid } from 'nanoid';
import { getZIndex } from '../../data/components';
import { COLOR } from '../enum';
import type { DraggableProps, HandlesType, ShapeType } from '../types';

export class Shape implements DraggableProps {
  type: ShapeType = 'text';

  id!: string;
  w: number = 0;
  h: number = 0;
  x: number = 0;
  y: number = 0;
  z: number = 0;
  axis: 'x' | 'y' | 'both' = 'x';
  grid: [number, number] = [1, 1];
  disableUserSelect: boolean = false;
  preventDeactivation: boolean = false;
  minWidth: number = 5;
  minHeight: number = 5;
  active: boolean = false;
  draggable: boolean = true;
  lockAspectRatio: boolean = false;
  resizable: boolean = true;
  parent: boolean = false;
  handles: HandlesType[] = [];
  handlesType: 'borders' | 'custom' | 'handles ' = 'borders';
  hasBorder!: boolean;
  showGrid: boolean = false;
  gridColor: string = '';
  show: boolean = false;
  lock: boolean = false;
  icon!: string;
  borderColor: COLOR = COLOR.BLACK;
  components?: DraggableProps[] | [] = [];
  /*  */
  [key: string]: any;
  constructor(config?: Partial<DraggableProps>) {
    for (const key in config) {
      if (!!config[key]) {
        this[key] = config[key];
      }
    }
    this.id = nanoid(8);
    this.z = getZIndex();
    this.hasBorder = false;
    this.backgroundColor = COLOR.WHITE;
  }
}
