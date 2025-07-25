export interface PageConfig {
  companyName: string;
  allowUploadFile: boolean;
}
export interface IResponse<T = any> {
  data: T;
  code: '200' | '500';
  msg: string;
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
