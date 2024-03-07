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
export interface AdditionalField {
  fieldId: string;
  fieldCode: string;
  fieldName: string;
  fieldType: string;
  status: string;
  share: string;
  isDel: string;
  deptId?: string;
  createBy: string;
  createTime: string;
  updateBy?: string;
  updateTime?: string;
  remark?: string;
}
