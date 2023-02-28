export interface IQueryParams {
    pageNum?: number,
    pageSize?: number,
    isAsc?: "desc",
    orderByColumn?: string,
}

export interface ITableResponse {
    code: number,
    msg: string,
    rows: Array<any>,
    total: number
}