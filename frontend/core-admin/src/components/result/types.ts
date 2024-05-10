interface Tip {
  index: number;
  name: string;
  msg: string;
}
export type ExcelResult = {
  sum: number;
  suc: number;
  exists: number;
  unknown: number;
  tips: Tip[];
};
