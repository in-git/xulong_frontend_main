import type { IResponse } from '@/api/config/types';
import { message, type TableColumnType } from 'ant-design-vue';

export const notify = <T = any>(data: IResponse<T>) => {
  if (data.code === 200) {
    return message.success(data.msg);
  } else {
    return message.error(data.msg);
  }
};
export const formatColumns = (columns: TableColumnType[]) => {
  return columns.map(e => {
    e.ellipsis = true;
    e.key = `${e.dataIndex}`;
    e.align = 'center';
    return e;
  });
};
