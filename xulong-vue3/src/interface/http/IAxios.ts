export interface IQueryParams {
    pageNum?: number,
    pageSize?: number,
    isAsc?: "desc",
    orderByColumn?: string,
    [key: string]: any
}
/*  */
export interface ITableResponse {
    code: number,
    msg: string,
    rows: Array<any>,
    total: number
}
/* 普通接口 */
export interface IResponse {
    code: number,
    msg: string,
    data: any
}