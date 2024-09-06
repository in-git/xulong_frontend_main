import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery({
  orderByColumn: 'order_num',
  isAsc: 'asc',
});
export const table = useTable({
  rowKey: 'menuId',
  moduleName: 'menu',
});
