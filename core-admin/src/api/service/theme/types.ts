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
  image?: any[];
  deptId: string;
  createTime: string;
  updateTime: null | string;
  placeholders: "0" | "1";
}
export interface LcdThemeResponse {
  groupId: string;
  name: string;
  count: number;
  items: LcdTheme[];
}
