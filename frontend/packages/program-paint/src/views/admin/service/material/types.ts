export type TreeData = {
  url: string;
  type: "video" | "image";
};

export type ITree = {
  title: string;
  id: string;
  expand?: boolean;
  children: ITree[];
  deep?: number;
  data: TreeData;
};
