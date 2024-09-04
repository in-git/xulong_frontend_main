import type { IResponse } from '@/api/config/types';
import { message } from 'ant-design-vue';

export const notify = <T = any>(data: IResponse<T>) => {
  if (data.code === 200) {
    return message.success(data.msg);
  } else {
    return message.error(data.msg);
  }
};
