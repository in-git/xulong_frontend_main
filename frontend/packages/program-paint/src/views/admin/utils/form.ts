import { TableColumnData } from "@arco-design/web-vue/es/table/interface";

export const getColumns = (
  columns: Array<TableColumnData>
): Array<TableColumnData> => {
  return JSON.parse(JSON.stringify(columns));
};
