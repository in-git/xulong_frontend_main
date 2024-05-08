import type { IQuery } from '@/api/config/types';

export const marketQuery = ref<IQuery>({
  isAsc: 'asc',
  pageSize: 50,
  pageNum: 1,
});
