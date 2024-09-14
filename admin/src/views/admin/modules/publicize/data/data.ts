import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery();
export const table = useTable({
  rowKey: 'id',
  moduleName: 'publicize',
});
export const dateFormat = 'YYYY-MM-DD HH:mm:ss';
export const timeFormat = 'HH:mm:ss';
