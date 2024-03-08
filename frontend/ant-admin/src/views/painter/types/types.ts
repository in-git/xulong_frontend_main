import type { COLOR, DEVICE_COLOR } from './enum';

export type HandlesType = 'tl' | 'tm' | 'tr' | 'ml' | 'mr' | 'bl' | 'bm' | 'br';

export type ShapeType =
  | 'text'
  | 'rect'
  | 'qrcode'
  | 'barcode'
  | 'image'
  | 'video'
  | 'd-qrcode'
  | 'd-text'
  | 'd-image'
  | 'd-barcode';

export type TextPosition =
  | 'flex-q'
  | 'flex-s'
  | 'flex-w'
  | 'flex-e'
  | 'flex-a'
  | 'flex-s'
  | 'flex-d'
  | 'flex-z'
  | 'flex-x'
  | 'flex-c';
export type DraggableHistory = {
  time: string;
  data: DraggableProps[];
  name: string;
};

export interface DraggableProps {
  /* ID,用于增删改查 */
  id: string;
  w: number;
  h: number;
  x: number;
  y: number;
  z: number;
  /* 控制水平|垂直移动 */
  axis: 'both' | 'x' | 'y';
  /* 步进，[x,y]轴 */
  grid: [number, number];
  /* 禁止用户选择里面的内容 */
  disableUserSelect: boolean;
  /* 点击外部关闭 */
  preventDeactivation: boolean;
  /* 最小宽度 */
  minWidth: number;
  /* 最小宽度 */
  minHeight: number;
  /* 是否为激活状态 */
  active: boolean;
  /* 是否允许拖拽 */
  draggable: boolean;
  /* 是否锁定大小 */
  lockAspectRatio: boolean;
  /* 是否允许调整大小 */
  resizable: boolean;
  /* 是否允许拖出框外 */
  parent: boolean;
  /* 控制手柄 */
  handles: Array<HandlesType>;
  handlesType: 'borders' | 'custom' | 'handles ';
  showGrid: boolean;
  gridColor: string;
  hasBorder: boolean;
  /* 背景颜色 */
  backgroundColor: COLOR;
  /* 隐藏图形 */
  show: boolean;
  /* 锁定图形，禁止任何操作 */
  lock: boolean;
  /* 每个形状对应的图标，显示在图层中 */
  icon: string;
  components?: DraggableProps[];
  type?: ShapeType;
  [key: string]: any;
}

export interface Stage extends Partial<DraggableProps> {
  /* 设备颜色 */
  deviceColor: DEVICE_COLOR;
  /* 模板名 */
  name: string;
  /* 价签尺寸ID */
  resolutionId: string;
  /* 如果存服务器上加载,则会填写这个字段 */
  templateId: string;
  /* 商品ID */
  goodsId: string;
  /* 屏幕类型 */
  screenType: 0 | 1;
  /* 版本号 */
  version: string;
  /* Disable  screen */
  disable: boolean;
}
