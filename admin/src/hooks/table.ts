import type { IQuery, TableConfig } from '@/api/config/types';

export const useQuery = (config?: Partial<IQuery>): Ref<IQuery> => {
  let obj: IQuery = {
    pageNum: 1,
    pageSize: 15,
    orderByColumn: 'create_time',
    isAsc: 'desc',
  };
  return ref<IQuery>(Object.assign(obj, config));
};
export const useTable = <T>(config?: Partial<TableConfig<T>>) => {
  let obj: TableConfig = {
    data: [],
    loading: false,
    keys: [],
    rowKey: '',
    moduleName: '',
  };
  return ref<TableConfig<T>>(Object.assign(obj, config));
};
