import type { Field } from '@/api/modules/data/field';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery<Field>();
export const table = useTable<Field>({
  rowKey: 'fieldId',
  moduleName: 'field',
});
