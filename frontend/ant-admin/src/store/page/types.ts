import type { TablePaginationConfig } from 'ant-design-vue';

export type TableSize = 'large' | 'middle' | 'small';

export interface PageSettings {
  theme: string;
  locale: string;
  direction: 'ltr' | 'rtl';
  wave: boolean;
  virtual: boolean;
  size?: 'small' | 'middle' | 'large' | undefined;
  autoInsertSpaceInButton: boolean;
  menuBackground: 'light' | 'dark';
  timeout: number;
  baseUrl: string;
  table: {
    bordered: boolean;
    size: TableSize;
    sticky: boolean;
  };
  pagination: TablePaginationConfig & {
    height: number;
  };
}
export type SystemModule =
  | 'tag'
  | 'field'
  | 'template'
  | 'resolution'
  | 'menu'
  | 'station'
  | 'product'
  | 'record';
