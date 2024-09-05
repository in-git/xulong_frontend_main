import type { IResponse } from '@/api/config/types';
import { message, type TableColumnType } from 'ant-design-vue';

export interface ColumnProps extends TableColumnType {
  show?: boolean;
}

export const notify = <T = any>(data: IResponse<T>) => {
  if (data.code === 200) {
    return message.success(data.msg);
  } else {
    return message.error(data.msg);
  }
};
export const formatColumns = (columns: ColumnProps[]) => {
  return columns.filter(e => {
    e.ellipsis = true;
    e.key = `${e.dataIndex}`;
    e.align = 'center';
    if (typeof e.show === 'undefined') {
      e.show = true;
    } else if (e.show) {
      console.log(e);

      return e;
    }
  });
};
