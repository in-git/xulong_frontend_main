import type { COLOR, DEVICE_COLOR } from './enum';

export type HandlesType = 'tl' | 'tm' | 'tr' | 'ml' | 'mr' | 'bl' | 'bm' | 'br';

export interface DraggableProps {
  /* ID,用于增删改查 */
  id: string;
  w: number;
  h: number;
  x: number;
  y: number;
  z: number;
  /* 控制水平|垂直移动 */
  axis: 'x' | 'y' | 'both';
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
  /* 组件类名，相当于class='**' */
  classNameDraggable: string;
  /* 在调整大小时，显示该样式 */
  classNameResizable: string;
  /* 在拖拽时，显示该样式 */
  classNameDragging: string;
  /* 组件在活跃的时候显示的类 */
  classNameActive: string;
  /* 缩放时手柄显示的类 */
  classNameHandle: string;
  /* 调整大小中显示的类 */
  classNameResizing: string;
  [key: string]: any;
  /* 隐藏图形 */
  show: boolean;
  /* 锁定图形，禁止任何操作 */
  lock: boolean;
  /* 是否具有外边框 */
  hasBorder: boolean;
  /* 每个形状对应的图标，显示在图层中 */
  icon: string;
}

export interface Stage {
  /* 价签的宽度 */
  w: number;
  /* 价签的高度 */
  h: number;
  /* 模板ID,由外部传入 */
  id: string;
  /* 背景颜色 */
  backgroundColor: COLOR;
  /* 放大倍数 */
  scale: number;
  /* 设备颜色 */
  deviceColor: DEVICE_COLOR;
  /* 模板名 */
  name: string;
  /* 价签尺寸ID */
  resolutionId: string;
  /* 如果存服务器上加载,则会填写这个字段 */
  templateId: string;
  /* 模板颜色，需要删除 */
  templateColor: string;
  /* 商品ID */
  goodsId: string;
  /* 屏幕类型 */
  type: 0 | 1;
  /* 版本号 */
  version: string;
  /*
    0:不分屏
    1:左右分屏
    2:上下分屏
  */
  split: '0' | '1' | '2';
  /* 子模板 */
  subs: Stage[];
  /* 组件列表 */
  components: HandlesType[];
  /* 别名 */
  alias?: 'a' | 'b';
  x: number;
  y: number;
}
