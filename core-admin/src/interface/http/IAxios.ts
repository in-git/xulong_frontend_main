export interface IQueryParams {
  pageNum: number;
  pageSize: number;
  isAsc?: "desc" | "asc" | string;
  orderByColumn?: string;
  total?: number;
  scope?: string;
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
export interface IResponse<T = undefined> {
  code: number;
  msg: string;
  data: T;
}
export interface TableConfig<T = undefined> {
  data: T[];
  loading: boolean;
  rowKey: string;
}
