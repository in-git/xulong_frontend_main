import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery();
export const table = useTable({
  rowKey: 'templateId',
  moduleName: 'theme-component',
});
