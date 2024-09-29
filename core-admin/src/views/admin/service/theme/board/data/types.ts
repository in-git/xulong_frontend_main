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
  /* 是否可移动 */
  draggable: boolean;
  /* 是否可调整大小 */
  resizable: boolean;
  /* 商品ID */
  productIds: string[];
  /* 模板名 */
  name: string;
  /* 层级 */
  z: number;
  /* 版本号 */
  version: number;
  scale: number;
  edit?: boolean;
  placeholders: "1" | "0";
}
