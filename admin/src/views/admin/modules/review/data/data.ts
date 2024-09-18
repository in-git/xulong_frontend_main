import type { Library } from '@/api/modules/data/library';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery<Library>();
export const table = useTable<Library>({
  rowKey: 'resId',
  moduleName: 'review',
});
