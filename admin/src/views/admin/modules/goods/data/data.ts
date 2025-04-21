import type { Goods } from '@/api/modules/data/goods';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery<Goods>();
export const table = useTable<Goods>({
  rowKey: 'goodsId',
  moduleName: 'goods',
});
