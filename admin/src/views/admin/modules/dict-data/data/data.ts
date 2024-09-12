import type { DictType } from '@/api/modules/auth/dict.type';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery<DictType>();
export const table = useTable({
  rowKey: 'dictId',
  moduleName: 'dict-data',
});
export const dictType = ref<string>('');
