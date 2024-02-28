import type { TableColumnType } from 'ant-design-vue';
import { defineStore } from 'pinia';
export interface TableColumn extends TableColumnType {
  title: string;
  dataIndex: string;
  width?: number;
  key: string;
  ellipsis: boolean;
}
export type Columns = {
  data: Array<{
    key: string;
    selected: TableColumn[];
    unselected: TableColumn[];
    raw: TableColumn[];
  }>;
};

const useColumnsStore = defineStore('columns', {
  state: (): Columns => {
    return {
      data: [],
    };
  },
  persist: true,
});

export default useColumnsStore;
