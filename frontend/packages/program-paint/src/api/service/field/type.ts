export interface Field {
  fieldId: string;
  fieldCode: string;
  fieldName: string;
  status: string;
  isDel: string;
  filedType: 0 | 1 | 2 | 3;
  modal?:boolean
}
