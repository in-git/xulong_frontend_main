export interface Field {
  fieldId: string;
  fieldName: string;
  status: string;
  isDel: string;
  fieldType: "0" | "1" | "2";
  modal?: boolean;
}
