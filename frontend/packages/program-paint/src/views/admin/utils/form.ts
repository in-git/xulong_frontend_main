import { TableColumnData } from '@arco-design/web-vue/es/table/interface';

// eslint-disable-next-line import/prefer-default-export
export const getColumns = (
  columns: Array<TableColumnData>
): Array<TableColumnData> => {
  return JSON.parse(JSON.stringify(columns));
};
