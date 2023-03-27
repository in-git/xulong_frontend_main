export interface TableHeader {
  dataIndex: string;
  title: string;
  width?: number | string;
  align?: 'left' | 'center' | 'right';
  fixed?: boolean | 'left' | 'right';
  ellipsis?: boolean;
  tooltip?: boolean;
  sortable?: boolean | 'custom';
  filterable?: boolean | 'custom';
  children?: TableHeader[];
  cellClass?: string;
  headerCellClass?: string;
  bodyCellClass?: string;
  summaryCellClass?: string;
  cellStyle?: Record<string, any>;
  headerCellStyle?: Record<string, any>;
  bodyCellStyle?: Record<string, any>;
  summaryCellStyle?: Record<string, any>;
  render?: (data: any) => any;
  slotName?: string;
  titleSlotName?: string;
}