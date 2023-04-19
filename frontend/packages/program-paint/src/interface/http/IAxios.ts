export interface IQueryParams {
    pageNum?: number,
    pageSize?: number,
    isAsc?: "desc",
    orderByColumn?: string,
    [key: string]: any
}
/*  */
export interface ITableResponse<T> {
    code: number,
    msg: string,
    rows: Array<T>,
    total: number
}
/* 普通接口 */
export interface IResponse<T> {
    code: number,
    msg: string,
    data: T
}