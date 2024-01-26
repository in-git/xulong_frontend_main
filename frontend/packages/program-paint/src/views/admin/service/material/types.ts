export type TreeData = {
  url: string;
  type: "video" | "image" | "folder";
};

export type ITree = {
  title: string;
  id: string;
  expand?: boolean;
  children: ITree[];
  deep?: number;
  data: TreeData;
  /* 用于编辑树的目录的标题 */
  treeEdit?: boolean;
  /* 用于编辑文件的标题 */
  fileEdit?: boolean;
};
