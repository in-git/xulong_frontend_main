export interface Field {
  fieldId: string;
  fieldName: string;
  fieldType: '1' | '0' | '2';
  status: '1' | '0';
  share: string;
  isDel: string;
  remark?: string;
  disable: boolean;
  deptId?: string;
  storeName?: any;
}
