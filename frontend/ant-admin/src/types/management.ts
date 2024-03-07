import type { TableColumnProps } from 'ant-design-vue';

export type Scope = '0' | '1' | '2' | '3';

export type DefaultColumn = Array<
  TableColumnProps & {
    default?: boolean;
  }
>;
