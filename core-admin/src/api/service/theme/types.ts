import { DragBox } from "@/views/admin/service/theme/board/data/types";

export interface LcdTheme {
  themeId: string;
  themeName: string;
  themeBoard: string;
  deptId: null;
  width?: number;
  height?: number;
  background: string;
  image: DragBox[];
  scale: number;
  imgSrc: string;
  category: string;
  share: "0" | "1";
  major: "0" | "1";
}
