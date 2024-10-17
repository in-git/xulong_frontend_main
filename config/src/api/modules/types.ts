export interface PageConfig {
  companyName: string;
  allowUploadFile: boolean;
}
export interface IResponse<T> {
  data: T;
  code: 200 | 500;
}
export interface AbutmentResponse {
  clientTypeName: string;
  users: any[];
  refs: Ref[];
  excelColumn: ExcelColumn[];
  file: string;
}

interface ExcelColumn {
  [key: string]: string;
}

interface Ref {
  origin: string;
  target: string;
}
