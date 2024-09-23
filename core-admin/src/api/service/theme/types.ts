import { DragBox } from "@/views/admin/service/theme/board/data/types";

export interface LcdTheme {
  themeId: string;
  themeName: string;
  groupsId: string;
  groupsIndex: number;
  category: string;
  scale: number;
  width: number;
  height: number;
  background: string;
  texture: string;
  imgSrc: string;
  videoArea: number;
  share: string;
  func: string;
  priority: number;
  image: null;
  deptId: string;
  createTime: string;
  updateTime: null | string;
}
export interface LcdThemeResponse {
  groupId: string;
  name: string;
  count: number;
  items: LcdTheme[];
}
