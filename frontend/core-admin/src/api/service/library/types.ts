export interface LibrarySize {
  sizeId: string;
  sizeDesc: string;
  width: number;
  height: number;
  createTime: string;
  updateTime?: any;
}
export interface Library {
  resId: string | undefined;
  name: string;
  type: "0" | "1" | "2" | "3" | "4" | "5";
  lang: string;
  word: string;
  uri: string;
  md5: string;
  format: string;
  bytes: number;
  oss?: string;
  status?: string;
  deptId: string;
  sizeId: string | number;
  createBy: string;
  createTime: string;
  updateBy?: any;
  updateTime?: any;
}
export interface RejectData {
  resId: string;
  reason: string;
}
