/* 所有能创建的类型的集合 */
export enum IType {
  RECT = "rect",
  TEXT = "text",
  SVG = "svg",
  CANVAS = "canvas",
  QRCODE = "qrcode",
  BARCODE = "barcode",
  DTEXT = "d-text",
  DQRCODE = "d-qrcode",
  DBARCODE = "d-barcode",
  DIMAGE = "d-image",
  DVIDEO = "d-video",
  NULL = "",
  IMAGE = "image",
  VIDEO = "video"
}

/* 控制手柄的名称 */
export type handlesType = "tl" | "tm" | "tr" | "ml" | "mr" | "bl" | "bm" | "br";
export interface IShapeProps {
  /* ID,用于增删改查 */
  id: string;
  w: number;
  h: number;
  x: number;
  y: number;
  z: number;
  /* 控制水平|垂直移动 */
  axis: "x" | "y" | "both";
  /* 步进，[x,y]轴 */
  grid: [number, number, number];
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
  handles: Array<handlesType>;

  /* 隐藏图形 */
  show: boolean;
  /* 锁定图形，禁止任何操作 */
  lock: boolean;
  /* 是否具有外边框 */
  hasBorder: boolean;
  /* 水平翻转 */
  flipX?: boolean;
  /* 垂直翻转 */
  swap?: boolean;
  /* 旋转 */
  rotate: number;
  type: IType;
  src?: string;
  borderColor?: string;
  bgcolor?: string;
  cacheSrc?: string;
  textPosition?: string;
  edit?: string;
  text?: string;
  /* 矩形真实坐标 */
  originX: number;
  originY: number;
  rotatable?: boolean | undefined;

  maxWidth: number;
  maxHeight: number;

  /* 禁用 */
  disabled?: boolean;

  overflow: boolean;
  className?: string;
  [key: string]: any;
}

export interface IShapeEvent {
  /* 激活触发 */
  activated: any;
  /* 失去焦点触发 */
  deactivated: any;
  /* 拖拽开始时触发 */
  dragStart: any;
  /* 拖拽过程中时触发 */
  dragging: any;
  /* 拖拽结束时触发 */
  dragEnd: any;
  /* 调整大小开始时触发 */
  resizeStart: any;
  /* 调整大小结束时触发 */
  resizeEnd: any;
}

/* 通用导航接口 */
export interface IShapeNavConfigProps {
  /* 是否显示图标 */
  showIcon: boolean;
  icon: any;
  title: string;
  type: IType;
  children?: Array<IShapeNavConfigProps>;
  showSubItems?: boolean;
  event?: any;
}
