export interface DragBox {
  x: number;
  y: number;
  w: number;
  h: number;
  /* 用于区分主题模板 */
  templateId: string;
  /* 预览图 */
  imageSrc: string;
  /* 用于增删改查 */
  id: string;
  draggable: boolean;
  resizable: boolean;
  productIds: string[];
  name: string;
}
