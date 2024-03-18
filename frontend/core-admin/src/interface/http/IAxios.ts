export interface IQueryParams {
  pageNum?: number;
  pageSize?: number;
  isAsc?: "desc" | "asc" | string;
  orderByColumn?: string;
  total: number;
  scoped?: "0" | "1";
  [key: string]: any;
}
/*  */
export interface ITableResponse<T> {
  [x: string]: any;
  code: number;
  msg: string;
  rows: Array<T>;
  total: number;
}
/* 普通接口 */
export interface IResponse<T> {
  code: number;
  msg: string;
  data: T;
}
