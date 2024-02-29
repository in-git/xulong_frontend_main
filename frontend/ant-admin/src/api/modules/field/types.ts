export interface Field {
  fieldId: string;
  fieldCode: string;
  fieldName: string;
  fieldType: string;
  status: '1' | '0';
  share: string;
  isDel: string;
  remark?: string;
  disable: boolean;
  deptId?: string;
  storeName?: any;
}
