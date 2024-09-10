import type { ThemeComponents } from '@/api/modules/lcd/theme.components';
import { useQuery, useTable } from '@/hooks/table';

export const allowEditMenu = ref(false);

export const query = useQuery<ThemeComponents>();
export const table = useTable({
  rowKey: 'templateId',
  moduleName: 'theme-component',
});
