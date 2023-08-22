export interface Field {
  fieldId: string;
  fieldName: string;
  status: string;
  isDel: string;
  filedType: 0 | 1 | 2 | 3;
  modal?:boolean
}
